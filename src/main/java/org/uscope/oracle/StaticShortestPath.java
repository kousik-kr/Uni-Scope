package org.uscope.oracle;

import org.uscope.core.function.ConstantFunction;
import org.uscope.core.graph.Edge;
import org.uscope.core.graph.Graph;
import org.uscope.core.metric.MetricId;
import org.uscope.core.path.Path;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.PriorityQueue;

public final class StaticShortestPath {
    public ShortestPathResult shortestPath(Graph graph, long source, long target, MetricId metric) {
        var lowerBoundGraph = new LowerBoundGraph(graph, metric);
        return dijkstra(graph, source, target, edge -> lowerBoundGraph.weight(edge));
    }

    public ShortestPathResult earliestArrivalPath(Graph graph, long source, long target, double departureTime) {
        return dijkstra(graph, source, target, new EdgeWeight() {
            private final HashMap<Long, Double> arrivals = new HashMap<>();

            @Override
            public double weight(Edge edge) {
                double time = arrivals.getOrDefault(edge.from(), departureTime);
                return edge.attributes().getOrDefault(MetricId.TRAVEL_TIME, new ConstantFunction(0.0)).valueAt(time);
            }

            @Override
            public void updateArrival(long node, double arrival) {
                arrivals.put(node, arrival);
            }
        }, departureTime);
    }

    private ShortestPathResult dijkstra(Graph graph, long source, long target, EdgeWeight weight) {
        return dijkstra(graph, source, target, weight, 0.0);
    }

    private ShortestPathResult dijkstra(Graph graph, long source, long target, EdgeWeight weight, double initialCost) {
        if (!graph.hasNode(source) || !graph.hasNode(target)) {
            return ShortestPathResult.notFound();
        }
        var dist = new HashMap<Long, Double>();
        var prev = new HashMap<Long, Edge>();
        var queue = new PriorityQueue<NodeLabel>(Comparator.comparingDouble(NodeLabel::cost).thenComparingLong(NodeLabel::node));
        dist.put(source, initialCost);
        weight.updateArrival(source, initialCost);
        queue.add(new NodeLabel(source, initialCost));

        while (!queue.isEmpty()) {
            var current = queue.poll();
            if (current.cost() > dist.getOrDefault(current.node(), Double.POSITIVE_INFINITY) + 1e-9) {
                continue;
            }
            if (current.node() == target) {
                break;
            }
            for (var edge : graph.outgoing(current.node())) {
                double w = weight.weight(edge);
                if (Double.isNaN(w) || w < 0.0) {
                    continue;
                }
                double candidate = current.cost() + w;
                if (candidate + 1e-9 < dist.getOrDefault(edge.to(), Double.POSITIVE_INFINITY)) {
                    dist.put(edge.to(), candidate);
                    weight.updateArrival(edge.to(), candidate);
                    prev.put(edge.to(), edge);
                    queue.add(new NodeLabel(edge.to(), candidate));
                }
            }
        }

        if (!dist.containsKey(target)) {
            return ShortestPathResult.notFound();
        }
        var edges = new ArrayList<Edge>();
        long node = target;
        while (node != source) {
            Edge edge = prev.get(node);
            if (edge == null) {
                return source == target ? new ShortestPathResult(true, 0.0, new Path(java.util.List.of())) : ShortestPathResult.notFound();
            }
            edges.add(edge);
            node = edge.from();
        }
        java.util.Collections.reverse(edges);
        return new ShortestPathResult(true, dist.get(target) - initialCost, new Path(edges));
    }

    @FunctionalInterface
    private interface EdgeWeight {
        double weight(Edge edge);

        default void updateArrival(long node, double arrival) {
        }
    }

    private record NodeLabel(long node, double cost) {
    }
}
