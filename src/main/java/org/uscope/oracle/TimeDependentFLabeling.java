package org.uscope.oracle;

import org.uscope.core.function.ConstantFunction;
import org.uscope.core.graph.Edge;
import org.uscope.core.graph.Graph;
import org.uscope.core.metric.MetricId;
import org.uscope.runtime.SolverStats;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.PriorityQueue;

public final class TimeDependentFLabeling {
    public FLabelResult compute(Graph graph, long source, double departureTime, double primaryBudget, SolverStats stats) {
        double deadline = Double.isInfinite(primaryBudget) ? Double.POSITIVE_INFINITY : departureTime + primaryBudget;
        var earliest = new HashMap<Long, Double>();
        var predecessor = new HashMap<Long, Edge>();
        var closed = new HashSet<Long>();
        var queue = new PriorityQueue<NodeLabel>(Comparator.comparingDouble(NodeLabel::time).thenComparingLong(NodeLabel::node));
        earliest.put(source, departureTime);
        queue.add(new NodeLabel(source, departureTime));

        while (!queue.isEmpty()) {
            var current = queue.poll();
            if (current.time() > earliest.getOrDefault(current.node(), Double.POSITIVE_INFINITY) + 1e-9) {
                continue;
            }
            if (current.time() > deadline + 1e-9) {
                break;
            }
            if (!closed.add(current.node())) {
                continue;
            }
            if (stats != null) {
                stats.increment("fLabelsClosed");
                stats.add("nodesExpanded", 1);
            }
            for (var edge : graph.outgoing(current.node())) {
                double travel = edge.attributes().getOrDefault(MetricId.TRAVEL_TIME, new ConstantFunction(0.0)).valueAt(current.time());
                double arrival = current.time() + travel;
                if (arrival > deadline + 1e-9) {
                    continue;
                }
                if (arrival + 1e-9 < earliest.getOrDefault(edge.to(), Double.POSITIVE_INFINITY)) {
                    earliest.put(edge.to(), arrival);
                    predecessor.put(edge.to(), edge);
                    queue.add(new NodeLabel(edge.to(), arrival));
                }
            }
        }
        return new FLabelResult(source, earliest, predecessor, closed);
    }

    private record NodeLabel(long node, double time) {
    }
}
