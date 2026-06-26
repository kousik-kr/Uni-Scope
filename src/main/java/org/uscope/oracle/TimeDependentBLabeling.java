package org.uscope.oracle;

import org.uscope.core.function.ConstantFunction;
import org.uscope.core.function.FunctionOps;
import org.uscope.core.graph.Edge;
import org.uscope.core.graph.Graph;
import org.uscope.core.metric.MetricId;
import org.uscope.runtime.SolverStats;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.PriorityQueue;

public final class TimeDependentBLabeling {
    public BLabelResult compute(Graph graph, long target, double latestArrivalTime, double lowerDepartureLimit, SolverStats stats) {
        var latest = new HashMap<Long, Double>();
        var successor = new HashMap<Long, Edge>();
        var closed = new HashSet<Long>();
        var queue = new PriorityQueue<NodeLabel>(Comparator.comparingDouble(NodeLabel::time).reversed().thenComparingLong(NodeLabel::node));
        latest.put(target, latestArrivalTime);
        queue.add(new NodeLabel(target, latestArrivalTime));

        while (!queue.isEmpty()) {
            var current = queue.poll();
            if (current.time() + 1e-9 < latest.getOrDefault(current.node(), Double.NEGATIVE_INFINITY)) {
                continue;
            }
            if (current.time() < lowerDepartureLimit - 1e-9) {
                break;
            }
            if (!closed.add(current.node())) {
                continue;
            }
            if (stats != null) {
                stats.increment("bLabelsClosed");
            }
            for (var edge : graph.incoming(current.node())) {
                var function = edge.attributes().getOrDefault(MetricId.TRAVEL_TIME, new ConstantFunction(0.0));
                double departure = FunctionOps.latestDeparture(function, current.time());
                if (departure < lowerDepartureLimit - 1e-9) {
                    continue;
                }
                if (departure > latest.getOrDefault(edge.from(), Double.NEGATIVE_INFINITY) + 1e-9) {
                    latest.put(edge.from(), departure);
                    successor.put(edge.from(), edge);
                    queue.add(new NodeLabel(edge.from(), departure));
                }
            }
        }
        return new BLabelResult(target, latest, successor, closed);
    }

    private record NodeLabel(long node, double time) {
    }
}
