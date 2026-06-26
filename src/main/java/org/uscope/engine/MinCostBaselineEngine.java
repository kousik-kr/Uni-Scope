package org.uscope.engine;

import org.uscope.archive.CandidateArchive;
import org.uscope.core.graph.Graph;
import org.uscope.core.query.CanonicalQuery;
import org.uscope.oracle.StaticShortestPath;

public final class MinCostBaselineEngine implements SearchEngine {
    @Override
    public String name() {
        return "MIN_COST_BASELINE";
    }

    @Override
    public void solve(Graph graph, CanonicalQuery query, CandidateArchive archive, SolverContext context) {
        var shortestPath = new StaticShortestPath();
        var result = query.isPointDeparture()
                ? shortestPath.earliestArrivalPath(graph, query.source(), query.target(), query.departureStart())
                : shortestPath.shortestPath(graph, query.source(), query.target(), query.primaryResource());
        if (!result.found() || result.path() == null || result.path().isEmpty()) {
            context.stats().increment("noPath");
            return;
        }
        CandidateFactory.validateAndAdd(graph, query, result.path(), query.departureStart(), name(), archive, context);
    }
}
