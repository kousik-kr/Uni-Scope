package org.uscope.oracle;

import org.uscope.core.graph.Graph;
import org.uscope.core.metric.MetricId;
import org.uscope.core.query.CanonicalQuery;
import org.uscope.runtime.SolverStats;

import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

public final class ResourceBoundBuilder {
    public ResourceBounds build(Graph graph, CanonicalQuery query, SolverStats stats) {
        var lowerBounds = new HashMap<MetricId, Map<Long, Double>>();
        for (var resource : query.resources()) {
            lowerBounds.put(resource.metric(), reverseDijkstra(graph, query.target(), resource.metric()));
        }
        Map<Long, Double> latestDeparture = Map.of();
        boolean latestDepartureEnabled = false;
        String latestDepartureStatus = "disabled: travel_time is not a finite constrained resource";
        double travelTimeBudget = travelTimeBudget(query);
        if (Double.isFinite(travelTimeBudget)) {
            double latestArrival = query.departureStart() + travelTimeBudget;
            var result = new TimeDependentBLabeling().compute(graph, query.target(), latestArrival, query.departureStart(), stats);
            latestDeparture = new HashMap<>();
            for (var node : graph.nodes()) {
                double value = result.latestDeparture(node.id());
                if (Double.isFinite(value)) {
                    latestDeparture.put(node.id(), value);
                }
            }
            latestDepartureEnabled = !latestDeparture.isEmpty();
            latestDepartureStatus = latestDepartureEnabled
                    ? "enabled: legacy backward labeling over FIFO-compatible travel-time functions"
                    : "disabled: legacy backward labeling produced no finite latest-departure values";
        }
        if (stats != null) {
            stats.put("fusionLatestDepartureStatus", latestDepartureStatus);
        }
        return new ResourceBounds(lowerBounds, latestDeparture, latestDepartureEnabled, latestDepartureStatus);
    }

    private static double travelTimeBudget(CanonicalQuery query) {
        double best = Double.POSITIVE_INFINITY;
        for (var resource : query.resources()) {
            if (resource.metric().equals(MetricId.TRAVEL_TIME)) {
                best = Math.min(best, resource.upperBound());
            }
        }
        for (var constraint : query.constraints()) {
            if (constraint.metric().equals(MetricId.TRAVEL_TIME)) {
                best = Math.min(best, constraint.upperBound());
            }
        }
        return best;
    }

    private Map<Long, Double> reverseDijkstra(Graph graph, long target, MetricId metric) {
        var dist = new HashMap<Long, Double>();
        var queue = new PriorityQueue<NodeDistance>(java.util.Comparator.comparingDouble(NodeDistance::distance));
        dist.put(target, 0.0);
        queue.add(new NodeDistance(target, 0.0));
        while (!queue.isEmpty()) {
            var current = queue.poll();
            if (current.distance() > dist.getOrDefault(current.node(), Double.POSITIVE_INFINITY) + 1e-9) {
                continue;
            }
            for (var edge : graph.incoming(current.node())) {
                double weight = edge.attributes().get(metric)
                        .map(f -> f.minValue(f.domainStart(), f.domainEnd()))
                        .orElse(0.0);
                double candidate = current.distance() + weight;
                if (candidate + 1e-9 < dist.getOrDefault(edge.from(), Double.POSITIVE_INFINITY)) {
                    dist.put(edge.from(), candidate);
                    queue.add(new NodeDistance(edge.from(), candidate));
                }
            }
        }
        return dist;
    }

    private record NodeDistance(long node, double distance) {
    }
}
