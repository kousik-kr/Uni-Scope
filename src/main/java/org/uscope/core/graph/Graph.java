package org.uscope.core.graph;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Graph {
    private final Map<Long, Node> nodes;
    private final Map<Long, Edge> edges;
    private final Map<Long, List<Edge>> outgoing;
    private final Map<Long, List<Edge>> incoming;

    public Graph(Collection<Node> nodes, Collection<Edge> edges) {
        var nodeMap = new LinkedHashMap<Long, Node>();
        for (var node : nodes) {
            if (nodeMap.put(node.id(), node) != null) {
                throw new IllegalArgumentException("Duplicate node id: " + node.id());
            }
        }
        var edgeMap = new LinkedHashMap<Long, Edge>();
        var out = new HashMap<Long, List<Edge>>();
        var in = new HashMap<Long, List<Edge>>();
        for (var node : nodeMap.values()) {
            out.put(node.id(), new ArrayList<>());
            in.put(node.id(), new ArrayList<>());
        }
        for (var edge : edges) {
            if (!nodeMap.containsKey(edge.from())) {
                throw new IllegalArgumentException("Edge " + edge.id() + " references missing source node " + edge.from());
            }
            if (!nodeMap.containsKey(edge.to())) {
                throw new IllegalArgumentException("Edge " + edge.id() + " references missing target node " + edge.to());
            }
            if (edgeMap.put(edge.id(), edge) != null) {
                throw new IllegalArgumentException("Duplicate edge id: " + edge.id());
            }
            out.get(edge.from()).add(edge);
            in.get(edge.to()).add(edge);
        }
        this.nodes = Collections.unmodifiableMap(nodeMap);
        this.edges = Collections.unmodifiableMap(edgeMap);
        this.outgoing = freeze(out);
        this.incoming = freeze(in);
    }

    private static Map<Long, List<Edge>> freeze(Map<Long, List<Edge>> map) {
        var frozen = new LinkedHashMap<Long, List<Edge>>();
        map.forEach((key, value) -> frozen.put(key, Collections.unmodifiableList(new ArrayList<>(value))));
        return Collections.unmodifiableMap(frozen);
    }

    public int nodeCount() {
        return nodes.size();
    }

    public int edgeCount() {
        return edges.size();
    }

    public Node node(long id) {
        Node node = nodes.get(id);
        if (node == null) {
            throw new IllegalArgumentException("Unknown node id: " + id);
        }
        return node;
    }

    public Edge edge(long id) {
        Edge edge = edges.get(id);
        if (edge == null) {
            throw new IllegalArgumentException("Unknown edge id: " + id);
        }
        return edge;
    }

    public boolean hasNode(long id) {
        return nodes.containsKey(id);
    }

    public boolean hasEdge(long id) {
        return edges.containsKey(id);
    }

    public List<Edge> outgoing(long nodeId) {
        if (!nodes.containsKey(nodeId)) {
            throw new IllegalArgumentException("Unknown node id: " + nodeId);
        }
        return outgoing.getOrDefault(nodeId, List.of());
    }

    public List<Edge> incoming(long nodeId) {
        if (!nodes.containsKey(nodeId)) {
            throw new IllegalArgumentException("Unknown node id: " + nodeId);
        }
        return incoming.getOrDefault(nodeId, List.of());
    }

    public Collection<Node> nodes() {
        return nodes.values();
    }

    public Collection<Edge> edges() {
        return edges.values();
    }

    public Graph withEdge(Edge replacement) {
        var newEdges = new ArrayList<Edge>();
        boolean found = false;
        for (var edge : edges.values()) {
            if (edge.id() == replacement.id()) {
                newEdges.add(replacement);
                found = true;
            } else {
                newEdges.add(edge);
            }
        }
        if (!found) {
            throw new IllegalArgumentException("Cannot replace missing edge id: " + replacement.id());
        }
        return new Graph(nodes.values(), newEdges);
    }

    public Graph withEdgeAttributes(Map<Long, EdgeAttributes> replacements) {
        var newEdges = new ArrayList<Edge>();
        for (var edge : edges.values()) {
            EdgeAttributes attrs = replacements.get(edge.id());
            newEdges.add(attrs == null ? edge : new Edge(edge.id(), edge.from(), edge.to(), attrs));
        }
        return new Graph(nodes.values(), newEdges);
    }
}
