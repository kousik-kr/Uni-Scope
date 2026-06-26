package org.uscope.oracle;

import org.uscope.core.graph.Edge;
import org.uscope.core.path.Path;

import java.util.ArrayList;
import java.util.Map;
import java.util.Set;

public final class BLabelResult {
    private final long target;
    private final Map<Long, Double> latestDeparture;
    private final Map<Long, Edge> successor;
    private final Set<Long> closed;

    public BLabelResult(long target, Map<Long, Double> latestDeparture, Map<Long, Edge> successor, Set<Long> closed) {
        this.target = target;
        this.latestDeparture = Map.copyOf(latestDeparture);
        this.successor = Map.copyOf(successor);
        this.closed = Set.copyOf(closed);
    }

    public boolean reached(long node) {
        return latestDeparture.containsKey(node);
    }

    public double latestDeparture(long node) {
        return latestDeparture.getOrDefault(node, Double.NEGATIVE_INFINITY);
    }

    public Set<Long> closed() {
        return closed;
    }

    public Map<Long, Double> latestDeparture() {
        return latestDeparture;
    }

    public Path pathFrom(long node) {
        if (!reached(node)) {
            return null;
        }
        var edges = new ArrayList<Edge>();
        long current = node;
        while (current != target) {
            Edge edge = successor.get(current);
            if (edge == null) {
                return new Path(java.util.List.of());
            }
            edges.add(edge);
            current = edge.to();
        }
        return new Path(edges);
    }
}
