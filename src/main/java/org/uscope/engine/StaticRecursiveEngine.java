package org.uscope.engine;

import org.uscope.archive.CandidateArchive;
import org.uscope.core.graph.Edge;
import org.uscope.core.graph.Graph;
import org.uscope.core.path.Path;
import org.uscope.core.query.CanonicalQuery;
import org.uscope.oracle.StaticShortestPath;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class StaticRecursiveEngine implements SearchEngine {
    @Override
    public String name() {
        return "STATIC_RECURSIVE";
    }

    @Override
    public void solve(Graph graph, CanonicalQuery query, CandidateArchive archive, SolverContext context) {
        new MinCostBaselineEngine().solve(graph, query, archive, context);
        if (context.deadline().expired() || query.searchParameters().recursionDepth() <= 0) {
            return;
        }
        List<Edge> anchors = rankedAnchors(graph, query);
        explore(graph, query, archive, context, query.source(), new ArrayList<>(), anchors, query.searchParameters().recursionDepth());
    }

    private void explore(Graph graph, CanonicalQuery query, CandidateArchive archive, SolverContext context,
                         long currentNode, List<Edge> prefix, List<Edge> anchors, int depth) {
        if (context.deadline().expired()) {
            return;
        }
        addCompletion(graph, query, archive, context, currentNode, prefix);
        if (depth <= 0) {
            return;
        }

        var shortest = new StaticShortestPath();
        int evaluated = 0;
        for (var anchor : anchors) {
            if (context.deadline().expired()) {
                return;
            }
            if (++evaluated > query.searchParameters().maxAnchors()) {
                return;
            }
            if (containsEdge(prefix, anchor.id()) || containsNode(prefix, anchor.to())) {
                continue;
            }
            var left = shortest.shortestPath(graph, currentNode, anchor.from(), query.primaryResource());
            if (!left.found()) {
                continue;
            }
            var nextEdges = new ArrayList<Edge>(prefix);
            nextEdges.addAll(left.path().edges());
            nextEdges.add(anchor);
            Path partial = tryPath(nextEdges);
            if (partial == null || !partial.isLoopless()) {
                continue;
            }
            context.stats().increment("anchorsEvaluated");
            explore(graph, query, archive, context, anchor.to(), nextEdges, anchors, depth - 1);
        }
    }

    private void addCompletion(Graph graph, CanonicalQuery query, CandidateArchive archive, SolverContext context,
                               long currentNode, List<Edge> prefix) {
        var shortest = new StaticShortestPath();
        var suffix = shortest.shortestPath(graph, currentNode, query.target(), query.primaryResource());
        if (!suffix.found()) {
            return;
        }
        var full = new ArrayList<Edge>(prefix);
        full.addAll(suffix.path().edges());
        Path path = tryPath(full);
        if (path != null && !path.isEmpty() && path.isLoopless()) {
            CandidateFactory.validateAndAdd(graph, query, path, query.departureStart(), name(), archive, context);
        }
    }

    private static List<Edge> rankedAnchors(Graph graph, CanonicalQuery query) {
        return graph.edges().stream()
                .filter(edge -> query.objectives().stream().anyMatch(objective ->
                        edge.attributes().get(objective.metric()).map(function ->
                                function.maxValue(function.domainStart(), function.domainEnd()) > 0.0).orElse(false)))
                .sorted(Comparator.<Edge>comparingDouble(edge -> -query.objectives().stream()
                        .mapToDouble(objective -> edge.attributes().get(objective.metric())
                                .map(function -> function.maxValue(function.domainStart(), function.domainEnd()))
                                .orElse(0.0))
                        .sum()).thenComparingLong(Edge::id))
                .limit(Math.max(0, query.searchParameters().maxAnchors()))
                .toList();
    }

    private static boolean containsEdge(List<Edge> edges, long edgeId) {
        return edges.stream().anyMatch(edge -> edge.id() == edgeId);
    }

    private static boolean containsNode(List<Edge> edges, long nodeId) {
        if (edges.isEmpty()) {
            return false;
        }
        if (edges.getFirst().from() == nodeId) {
            return true;
        }
        return edges.stream().anyMatch(edge -> edge.to() == nodeId);
    }

    private static Path tryPath(List<Edge> edges) {
        try {
            return new Path(edges);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
