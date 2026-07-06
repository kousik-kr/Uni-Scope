package org.uscope.core.query;

import org.uscope.core.graph.Graph;
import org.uscope.core.metric.MetricId;
import org.uscope.oracle.StaticShortestPath;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public final class QueryCompiler {
    public CanonicalQuery compile(Graph graph, RawQuery rawQuery) {
        if (!graph.hasNode(rawQuery.source())) {
            throw new IllegalArgumentException("Query source node does not exist: " + rawQuery.source());
        }
        if (!graph.hasNode(rawQuery.target())) {
            throw new IllegalArgumentException("Query target node does not exist: " + rawQuery.target());
        }

        MetricId primary = selectPrimaryResource(rawQuery.constraints());
        var constraints = new ArrayList<CanonicalConstraint>();
        for (var spec : rawQuery.constraints()) {
            constraints.add(new CanonicalConstraint(spec.metric(), resolveBudget(graph, rawQuery, spec), spec));
        }
        boolean hasPrimary = constraints.stream().anyMatch(c -> c.metric().equals(primary));
        if (!hasPrimary) {
            constraints.add(new CanonicalConstraint(primary, Double.POSITIVE_INFINITY, null));
        }

        return new CanonicalQuery(rawQuery.queryId(), rawQuery.source(), rawQuery.target(),
                rawQuery.departure().start(), rawQuery.departure().end(), primary, constraints,
                rawQuery.resources(), rawQuery.objectives(), rawQuery.preference(), rawQuery.outputMode(),
                rawQuery.policy(), rawQuery.searchParameters(), rawQuery.intervalFieldsPresent(),
                rawQuery.ignoreIntervalFieldsForFusion());
    }

    private static MetricId selectPrimaryResource(List<ConstraintSpec> constraints) {
        if (constraints == null || constraints.isEmpty()) {
            return MetricId.TRAVEL_TIME;
        }
        var metrics = new LinkedHashSet<MetricId>();
        for (var constraint : constraints) {
            metrics.add(constraint.metric());
        }
        if (metrics.contains(MetricId.TRAVEL_TIME)) {
            return MetricId.TRAVEL_TIME;
        }
        return metrics.iterator().next();
    }

    private static double resolveBudget(Graph graph, RawQuery rawQuery, ConstraintSpec spec) {
        if (spec.expression() == BudgetExpression.ABSOLUTE) {
            return spec.value();
        }
        var shortestPath = new StaticShortestPath();
        return switch (spec.expression()) {
            case FASTEST_PLUS_PERCENT -> {
                var result = shortestPath.shortestPath(graph, rawQuery.source(), rawQuery.target(), MetricId.TRAVEL_TIME);
                if (!result.found()) {
                    yield Double.POSITIVE_INFINITY;
                }
                double pct = spec.value() > 5.0 ? spec.value() / 100.0 : spec.value();
                yield result.cost() * (1.0 + pct);
            }
            case FASTEST_PLUS_ABSOLUTE -> {
                var result = shortestPath.shortestPath(graph, rawQuery.source(), rawQuery.target(), MetricId.TRAVEL_TIME);
                yield result.found() ? result.cost() + spec.value() : Double.POSITIVE_INFINITY;
            }
            case SHORTEST_MULTIPLIER -> {
                var result = shortestPath.shortestPath(graph, rawQuery.source(), rawQuery.target(), MetricId.DISTANCE);
                yield result.found() ? result.cost() * spec.value() : Double.POSITIVE_INFINITY;
            }
            case ABSOLUTE -> spec.value();
        };
    }
}
