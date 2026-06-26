package org.uscope.core.path;

import org.uscope.core.graph.Edge;

import java.util.ArrayList;
import java.util.List;

public final class PathBuilder {
    private final List<Edge> edges = new ArrayList<>();

    public PathBuilder add(Edge edge) {
        if (!edges.isEmpty() && edges.getLast().to() != edge.from()) {
            throw new IllegalArgumentException("Cannot add disconnected edge " + edge.id());
        }
        edges.add(edge);
        return this;
    }

    public PathBuilder addAll(Path path) {
        for (var edge : path.edges()) {
            add(edge);
        }
        return this;
    }

    public Path build() {
        return new Path(edges);
    }
}
