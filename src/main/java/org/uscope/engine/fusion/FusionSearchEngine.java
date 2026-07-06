package org.uscope.engine.fusion;

import org.uscope.archive.CandidateArchive;
import org.uscope.archive.CandidatePath;
import org.uscope.archive.UtilityScorer;
import org.uscope.core.graph.Edge;
import org.uscope.core.graph.Graph;
import org.uscope.core.metric.MetricId;
import org.uscope.core.path.Path;
import org.uscope.core.path.PathBuilder;
import org.uscope.core.path.PathValidator;
import org.uscope.core.query.CanonicalQuery;
import org.uscope.oracle.ResourceBoundBuilder;
import org.uscope.oracle.ResourceBounds;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.PriorityQueue;

public final class FusionSearchEngine implements org.uscope.engine.SearchEngine {
    @Override
    public String name() {
        return "FUSION";
    }

    @Override
    public void solve(Graph graph, CanonicalQuery query, CandidateArchive archive, org.uscope.engine.SolverContext context) {
        CanonicalQuery normalized = query.isPointDeparture() ? query : query.withPointDeparture(query.departureStart());
        var policy = new CompiledPolicy(normalized.policy(), normalized.objectives());
        var plan = classify(normalized);
        var bounds = new ResourceBoundBuilder().build(graph, normalized, context.stats());
        var store = new FusionLabelStore();
        var frontier = new PriorityQueue<FusionLabel>(policy.comparator());
        var source = FusionLabel.source(normalized.source(), normalized.departureStart());
        store.add(source);
        frontier.add(source);

        long step = 0;
        while (!frontier.isEmpty() && !context.deadline().expired()) {
            if (plan.adaptationMode() == ExecutionPlan.AdaptationMode.ANYTIME && normalized.searchParameters().timeLimitMillis() > 0 && step++ > normalized.searchParameters().timeLimitMillis()) {
                break;
            }
            FusionLabel label = frontier.poll();
            if (label == null || label.stale()) {
                continue;
            }
            if (prune(label, normalized, bounds)) {
                continue;
            }
            if (label.vertex() == normalized.target()) {
                finalizeLabel(graph, normalized, archive, context.validator(), policy, label);
                continue;
            }
            for (var edge : graph.outgoing(label.vertex())) {
                if (label.visited().contains(edge.to())) {
                    continue;
                }
                FusionLabel next = relax(edge, label, normalized);
                if (next == null || prune(next, normalized, bounds)) {
                    continue;
                }
                if (isDominated(store.labels(next.vertex()), next, policy)) {
                    continue;
                }
                removeDominated(store, frontier, next, policy);
                store.add(next);
                frontier.add(next);
            }
        }
    }

    private ExecutionPlan classify(CanonicalQuery query) {
        if (query.policy().executionMode() == org.uscope.core.query.ExecutionMode.ADAPTIVE_ANYTIME) {
            return ExecutionPlan.adaptive(archiveMode(query));
        }
        return ExecutionPlan.exact(archiveMode(query));
    }

    private ExecutionPlan.ArchiveMode archiveMode(CanonicalQuery query) {
        return switch (query.policy().type()) {
            case TOP_K -> ExecutionPlan.ArchiveMode.TOP_K;
            case PARETO -> ExecutionPlan.ArchiveMode.PARETO;
            case WEIGHTED, LEXICOGRAPHIC -> ExecutionPlan.ArchiveMode.BEST;
        };
    }

    private boolean prune(FusionLabel label, CanonicalQuery query, ResourceBounds bounds) {
        for (var resource : query.resources()) {
            double value = label.resources().get(resource.metric());
            if (value > resource.upperBound() + 1e-9) {
                return true;
            }
            double lb = bounds.lowerBound(resource.metric(), label.vertex());
            if (Double.isFinite(lb) && value + lb > resource.upperBound() + 1e-9) {
                return true;
            }
        }
        double latestDeparture = bounds.latestDeparture(label.vertex());
        if (latestDeparture == Double.POSITIVE_INFINITY) {
            return false;
        }
        return label.arrivalTime() > latestDeparture + 1e-9;
    }

    private FusionLabel relax(Edge edge, FusionLabel label, CanonicalQuery query) {
        double travelTime = edge.attributes().getOrDefault(MetricId.TRAVEL_TIME, new org.uscope.core.function.ConstantFunction(0.0)).valueAt(label.arrivalTime());
        double nextArrival = label.arrivalTime() + travelTime;
        var nextResources = label.resources().add(MetricId.TRAVEL_TIME, travelTime);
        var nextObjectives = label.objectives();
        for (var resource : query.resources()) {
            if (resource.metric().equals(MetricId.TRAVEL_TIME)) {
                continue;
            }
            nextResources = nextResources.add(resource.metric(), edge.attributes().value(resource.metric(), label.arrivalTime()));
        }
        for (var objective : query.objectives()) {
            nextObjectives = nextObjectives.add(objective.metric(), edge.attributes().value(objective.metric(), label.arrivalTime()));
        }
        return label.extend(edge, nextArrival, nextResources, nextObjectives);
    }

    private boolean isDominated(java.util.List<FusionLabel> existing, FusionLabel candidate, CompiledPolicy policy) {
        for (var label : existing) {
            if (dominates(label, candidate, policy)) {
                return true;
            }
        }
        return false;
    }

    private boolean dominates(FusionLabel left, FusionLabel right, CompiledPolicy policy) {
        if (left.vertex() != right.vertex()) {
            return false;
        }
        if (left.arrivalTime() > right.arrivalTime() + 1e-9) {
            return false;
        }
        if (!resourceNoWorse(left, right)) {
            return false;
        }
        return policy.dominatesObjectives(left, right);
    }

    private boolean resourceNoWorse(FusionLabel left, FusionLabel right) {
        var keys = new HashSet<>(left.resources().asMap().keySet());
        keys.addAll(right.resources().asMap().keySet());
        for (var metric : keys) {
            if (left.resources().get(metric) > right.resources().get(metric) + 1e-9) {
                return false;
            }
        }
        return true;
    }

    private void removeDominated(FusionLabelStore store, PriorityQueue<FusionLabel> frontier, FusionLabel candidate, CompiledPolicy policy) {
        var list = new java.util.ArrayList<>(store.labels(candidate.vertex()));
        for (var existing : list) {
            if (dominates(candidate, existing, policy)) {
                store.remove(existing);
                frontier.remove(existing);
            }
        }
    }

    private void finalizeLabel(Graph graph, CanonicalQuery query, CandidateArchive archive, PathValidator validator,
                               CompiledPolicy policy, FusionLabel label) {
        var path = buildPath(label);
        if (path == null || !path.isLoopless()) {
            return;
        }
        var validation = validator.validate(graph, path, query, query.departureStart());
        if (!validation.valid()) {
            return;
        }
        var scorer = new UtilityScorer(query.objectives(), query.preference());
        var candidate = new CandidatePath(path, validation.evaluation(), scorer.score(validation.evaluation().objectives()), scorer.normalizedBenefits(validation.evaluation().objectives()), validation.slacks(), name());
        policy.updateArchive(archive, candidate);
    }

    private Path buildPath(FusionLabel label) {
        var builder = new PathBuilder();
        var stack = new ArrayDeque<Edge>();
        FusionLabel cursor = label;
        while (cursor != null && cursor.predecessor() != null) {
            stack.push(cursor.predecessor().edge());
            cursor = cursor.predecessor().label();
        }
        while (!stack.isEmpty()) {
            builder.add(stack.pop());
        }
        return builder.build();
    }
}