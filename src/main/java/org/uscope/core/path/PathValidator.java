package org.uscope.core.path;

import org.uscope.core.graph.Graph;
import org.uscope.core.metric.MetricId;
import org.uscope.core.query.CanonicalQuery;
import org.uscope.core.result.ConstraintSlack;

import java.util.ArrayList;
import java.util.HashSet;

public final class PathValidator {
    public ValidationResult validate(Graph graph, Path path, CanonicalQuery query, double departureTime) {
        if (path == null || path.isEmpty()) {
            return new ValidationResult(false, "Path is empty.", null, ListUtil.emptySlacks());
        }
        if (path.source() != query.source()) {
            return new ValidationResult(false, "Path source " + path.source() + " does not match query source " + query.source() + ".", null, ListUtil.emptySlacks());
        }
        if (path.target() != query.target()) {
            return new ValidationResult(false, "Path target " + path.target() + " does not match query target " + query.target() + ".", null, ListUtil.emptySlacks());
        }
        var seen = new HashSet<Long>();
        for (long node : path.nodeIds()) {
            if (!seen.add(node)) {
                return new ValidationResult(false, "Path repeats node " + node + ".", null, ListUtil.emptySlacks());
            }
        }
        for (var edge : path.edges()) {
            if (!graph.hasEdge(edge.id())) {
                return new ValidationResult(false, "Path uses edge absent from graph: " + edge.id(), null, ListUtil.emptySlacks());
            }
        }

        var evaluation = PathMetrics.evaluate(graph, path, departureTime, query.resourceMetrics(), query.objectiveMetrics());
        var slacks = new ArrayList<ConstraintSlack>();
        boolean feasible = true;
        for (var constraint : query.constraints()) {
            MetricId metric = constraint.metric();
            double value = evaluation.resources().get(metric);
            double upper = constraint.upperBound();
            double slack = upper - value;
            slacks.add(new ConstraintSlack(metric, value, upper, slack));
            if (slack < -1e-9) {
                feasible = false;
            }
        }
        if (!Double.isFinite(evaluation.arrivalTime()) && !Double.isInfinite(evaluation.arrivalTime())) {
            return new ValidationResult(false, "Path evaluation produced an invalid arrival time.", evaluation, slacks);
        }
        return new ValidationResult(feasible, feasible ? "OK" : "Constraint violation.", evaluation, slacks);
    }

    private static final class ListUtil {
        private static java.util.List<ConstraintSlack> emptySlacks() {
            return java.util.List.of();
        }
    }
}
