package org.uscope.oracle;

import org.uscope.core.graph.Edge;
import org.uscope.core.graph.Graph;
import org.uscope.core.metric.MetricId;
import org.uscope.core.query.CanonicalQuery;
import org.uscope.runtime.SolverStats;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;

public final class FeasibleRegionBuilder {
    public FeasibleRegion build(Graph graph, CanonicalQuery query, SolverStats stats) {
        if (query.isPointDeparture()) {
            return buildPoint(graph, query, stats);
        }
        return buildInterval(graph, query, stats);
    }

    public FeasibleRegion buildPoint(Graph graph, CanonicalQuery query, SolverStats stats) {
        double budget = query.primaryBudget();
        var f = new TimeDependentFLabeling().compute(graph, query.source(), query.departureStart(), budget, stats);
        double latestArrival = Double.isInfinite(budget) ? Double.POSITIVE_INFINITY : query.departureStart() + budget;
        if (Double.isInfinite(latestArrival)) {
            latestArrival = query.departureStart() + estimateFiniteBudget(graph, query);
        }
        var b = new TimeDependentBLabeling().compute(graph, query.target(), latestArrival, query.departureStart(), stats);

        var nodes = new HashSet<Long>();
        for (long node : f.closed()) {
            if (b.closed().contains(node) && f.arrival(node) <= b.latestDeparture(node) + 1e-9) {
                nodes.add(node);
            }
        }

        var edgeIds = new HashSet<Long>();
        for (var edge : graph.edges()) {
            if (!nodes.contains(edge.from()) || !nodes.contains(edge.to())) {
                continue;
            }
            double atFrom = f.arrival(edge.from());
            double latestAtTo = b.latestDeparture(edge.to());
            double travel = edge.attributes().value(MetricId.TRAVEL_TIME, atFrom);
            if (atFrom + travel <= latestAtTo + 1e-9 && isObjectiveRelevant(edge, query)) {
                edgeIds.add(edge.id());
            }
        }

        var baseline = new StaticShortestPath().earliestArrivalPath(graph, query.source(), query.target(), query.departureStart());
        if (baseline.found()) {
            baseline.path().edges().forEach(e -> edgeIds.add(e.id()));
        }

        if (stats != null) {
            stats.add("feasibleNodes", nodes.size());
            stats.add("feasibleEdges", edgeIds.size());
        }
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("forwardClosed", f.closed().size());
        details.put("backwardClosed", b.closed().size());
        details.put("feasibleNodes", nodes.size());
        details.put("feasibleEdges", edgeIds.size());
        return new FeasibleRegion(SetCopy.copy(nodes), SetCopy.copy(edgeIds), details);
    }

    public FeasibleRegion buildStatic(Graph graph, CanonicalQuery query, SolverStats stats) {
        return buildPoint(graph, query.withPointDeparture(query.departureStart()), stats);
    }

    public FeasibleRegion buildInterval(Graph graph, CanonicalQuery query, SolverStats stats) {
        var nodes = new HashSet<Long>();
        var edges = new HashSet<Long>();
        double[] samples = query.departureStart() == query.departureEnd()
                ? new double[]{query.departureStart()}
                : new double[]{query.departureStart(), (query.departureStart() + query.departureEnd()) / 2.0, query.departureEnd()};
        for (double departure : samples) {
            var region = buildPoint(graph, query.withPointDeparture(departure), stats);
            nodes.addAll(region.nodes());
            edges.addAll(region.edgeIds());
        }
        var details = new LinkedHashMap<String, Object>();
        details.put("sampleDepartures", samples.length);
        details.put("feasibleNodes", nodes.size());
        details.put("feasibleEdges", edges.size());
        return new FeasibleRegion(SetCopy.copy(nodes), SetCopy.copy(edges), details);
    }

    private static boolean isObjectiveRelevant(Edge edge, CanonicalQuery query) {
        if (query.objectives().isEmpty()) {
            return true;
        }
        for (var objective : query.objectives()) {
            var function = edge.attributes().get(objective.metric());
            if (function.isPresent() && function.get().maxValue(function.get().domainStart(), function.get().domainEnd()) > 0.0) {
                return true;
            }
        }
        return false;
    }

    private static double estimateFiniteBudget(Graph graph, CanonicalQuery query) {
        var result = new StaticShortestPath().shortestPath(graph, query.source(), query.target(), query.primaryResource());
        return result.found() ? result.cost() * 2.0 + 1.0 : 1_000_000.0;
    }

    private static final class SetCopy {
        private static <T> java.util.Set<T> copy(java.util.Set<T> set) {
            return java.util.Collections.unmodifiableSet(new java.util.LinkedHashSet<>(set));
        }
    }
}
