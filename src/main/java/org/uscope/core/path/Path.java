package org.uscope.core.path;

import org.uscope.core.graph.Edge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Path {
    private final List<Edge> edges;

    public Path(List<Edge> edges) {
        this.edges = Collections.unmodifiableList(new ArrayList<>(edges == null ? List.of() : edges));
        validateConnected();
    }

    public static Path empty(long nodeId) {
        return new Path(List.of());
    }

    public static Path of(List<Edge> edges) {
        return new Path(edges);
    }

    public List<Edge> edges() {
        return edges;
    }

    public List<Long> edgeIds() {
        return edges.stream().map(Edge::id).toList();
    }

    public boolean isEmpty() {
        return edges.isEmpty();
    }

    public int edgeCount() {
        return edges.size();
    }

    public long source() {
        if (edges.isEmpty()) {
            throw new IllegalStateException("Empty path has no source.");
        }
        return edges.getFirst().from();
    }

    public long target() {
        if (edges.isEmpty()) {
            throw new IllegalStateException("Empty path has no target.");
        }
        return edges.getLast().to();
    }

    public List<Long> nodeIds() {
        if (edges.isEmpty()) {
            return List.of();
        }
        var nodes = new ArrayList<Long>();
        nodes.add(edges.getFirst().from());
        for (var edge : edges) {
            nodes.add(edge.to());
        }
        return Collections.unmodifiableList(nodes);
    }

    public boolean isLoopless() {
        var seen = new HashSet<Long>();
        for (long node : nodeIds()) {
            if (!seen.add(node)) {
                return false;
            }
        }
        return true;
    }

    public Path append(Edge edge) {
        var copy = new ArrayList<>(edges);
        copy.add(edge);
        return new Path(copy);
    }

    public Path append(Path suffix) {
        if (suffix == null || suffix.isEmpty()) {
            return this;
        }
        if (isEmpty()) {
            return suffix;
        }
        if (target() != suffix.source()) {
            throw new IllegalArgumentException("Cannot append disconnected path: " + target() + " != " + suffix.source());
        }
        var copy = new ArrayList<>(edges);
        copy.addAll(suffix.edges());
        return new Path(copy);
    }

    public static Path concat(Path left, Edge middle, Path right) {
        var edges = new ArrayList<Edge>();
        if (left != null) {
            edges.addAll(left.edges());
        }
        if (middle != null) {
            edges.add(middle);
        }
        if (right != null) {
            edges.addAll(right.edges());
        }
        return new Path(edges);
    }

    public Map<String, Object> asMap() {
        var map = new LinkedHashMap<String, Object>();
        map.put("edgeIds", edgeIds());
        map.put("nodeIds", nodeIds());
        map.put("edgeCount", edgeCount());
        return map;
    }

    private void validateConnected() {
        for (int i = 1; i < edges.size(); i++) {
            long previousTo = edges.get(i - 1).to();
            long currentFrom = edges.get(i).from();
            if (previousTo != currentFrom) {
                throw new IllegalArgumentException("Disconnected edge sequence at index " + i + ": " + previousTo + " != " + currentFrom);
            }
        }
    }

    @Override
    public String toString() {
        return "Path" + edgeIds();
    }
}
