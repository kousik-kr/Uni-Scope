package org.uscope.oracle;

import org.uscope.core.graph.Edge;
import org.uscope.core.graph.Graph;
import org.uscope.core.metric.MetricId;

import java.util.HashMap;
import java.util.Map;

public final class LowerBoundGraph {
    private final Graph graph;
    private final MetricId metric;
    private final Map<Long, Double> weights = new HashMap<>();

    public LowerBoundGraph(Graph graph, MetricId metric) {
        this.graph = graph;
        this.metric = metric;
        for (var edge : graph.edges()) {
            weights.put(edge.id(), lowerBound(edge, metric));
        }
    }

    public double weight(Edge edge) {
        return weights.getOrDefault(edge.id(), Double.POSITIVE_INFINITY);
    }

    public Graph graph() {
        return graph;
    }

    public MetricId metric() {
        return metric;
    }

    private static double lowerBound(Edge edge, MetricId metric) {
        return edge.attributes().get(metric)
                .map(f -> f.minValue(f.domainStart(), f.domainEnd()))
                .orElse(0.0);
    }
}
