package org.uscope.engine.point;

import org.uscope.archive.CandidateArchive;
import org.uscope.core.graph.Edge;
import org.uscope.core.graph.Graph;
import org.uscope.core.metric.MetricId;
import org.uscope.core.path.Path;
import org.uscope.core.query.CanonicalQuery;
import org.uscope.engine.CandidateFactory;
import org.uscope.engine.MinCostBaselineEngine;
import org.uscope.engine.SearchEngine;
import org.uscope.engine.SolverContext;
import org.uscope.oracle.FeasibleRegion;
import org.uscope.oracle.FeasibleRegionBuilder;
import org.uscope.oracle.StaticShortestPath;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class PointTDEdgePivotEngine implements SearchEngine {
    @Override
    public String name() {
        return "POINT_TD_EDGE_PIVOT";
    }

    @Override
    public void solve(Graph graph, CanonicalQuery query, CandidateArchive archive, SolverContext context) {
        new MinCostBaselineEngine().solve(graph, query, archive, context);
        if (context.deadline().expired()) {
            return;
        }

        FeasibleRegion region = new FeasibleRegionBuilder().buildPoint(graph, query, context.stats());
        List<Edge> anchors = rankedAnchors(graph, query, region);
        int evaluated = 0;
        for (var anchor : anchors) {
            if (context.deadline().expired()) {
                return;
            }
            if (++evaluated > query.searchParameters().maxAnchors()) {
                break;
            }
            context.stats().increment("anchorsEvaluated");
            evaluateAnchor(graph, query, archive, context, anchor);
        }
    }

    private void evaluateAnchor(Graph graph, CanonicalQuery query, CandidateArchive archive, SolverContext context, Edge anchor) {
        var shortest = new StaticShortestPath();
        var left = shortest.earliestArrivalPath(graph, query.source(), anchor.from(), query.departureStart());
        if (!left.found()) {
            return;
        }
        double atAnchor = arrival(graph, left.path(), query.departureStart());
        double afterAnchor = atAnchor + anchor.attributes().value(MetricId.TRAVEL_TIME, atAnchor);
        var right = shortest.earliestArrivalPath(graph, anchor.to(), query.target(), afterAnchor);
        if (!right.found()) {
            return;
        }

        var edges = new ArrayList<Edge>();
        edges.addAll(left.path().edges());
        edges.add(anchor);
        edges.addAll(right.path().edges());
        Path path = tryPath(edges);
        if (path == null || path.isEmpty() || !path.isLoopless()) {
            context.stats().increment("loopRejections");
            return;
        }
        CandidateFactory.validateAndAdd(graph, query, path, query.departureStart(), name(), archive, context);
    }

    private static double arrival(Graph graph, Path path, double departure) {
        double clock = departure;
        for (var edge : path.edges()) {
            clock += edge.attributes().value(MetricId.TRAVEL_TIME, clock);
        }
        return clock;
    }

    private static List<Edge> rankedAnchors(Graph graph, CanonicalQuery query, FeasibleRegion region) {
        return graph.edges().stream()
                .filter(edge -> region.containsEdge(edge.id()))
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

    private static Path tryPath(List<Edge> edges) {
        try {
            return new Path(edges);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
