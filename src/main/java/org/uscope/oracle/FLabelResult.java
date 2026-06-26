package org.uscope.oracle;

import org.uscope.core.graph.Edge;
import org.uscope.core.path.Path;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

public final class FLabelResult {
    private final long source;
    private final Map<Long, Double> earliestArrival;
    private final Map<Long, Edge> predecessor;
    private final Set<Long> closed;

    public FLabelResult(long source, Map<Long, Double> earliestArrival, Map<Long, Edge> predecessor, Set<Long> closed) {
        this.source = source;
        this.earliestArrival = Map.copyOf(earliestArrival);
        this.predecessor = Map.copyOf(predecessor);
        this.closed = Set.copyOf(closed);
    }

    public boolean reached(long node) {
        return earliestArrival.containsKey(node);
    }

    public double arrival(long node) {
        return earliestArrival.getOrDefault(node, Double.POSITIVE_INFINITY);
    }

    public Set<Long> closed() {
        return closed;
    }

    public Map<Long, Double> earliestArrival() {
        return earliestArrival;
    }

    public Path pathTo(long node) {
        if (!reached(node)) {
            return null;
        }
        var edges = new ArrayList<Edge>();
        long current = node;
        while (current != source) {
            Edge edge = predecessor.get(current);
            if (edge == null) {
                return new Path(java.util.List.of());
            }
            edges.add(edge);
            current = edge.from();
        }
        Collections.reverse(edges);
        return new Path(edges);
    }
}
