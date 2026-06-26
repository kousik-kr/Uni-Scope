package org.uscope.engine;

import org.uscope.archive.ArchiveFactory;
import org.uscope.archive.UtilityScorer;
import org.uscope.core.graph.Graph;
import org.uscope.core.path.PathValidator;
import org.uscope.core.query.QueryCompiler;
import org.uscope.core.query.RawQuery;
import org.uscope.core.result.RouteResult;
import org.uscope.core.result.SolverResult;
import org.uscope.core.result.SolverStatus;
import org.uscope.runtime.Deadline;
import org.uscope.runtime.MemoizationCache;
import org.uscope.runtime.SolverStats;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Random;

public final class UScopeSolver {
    public SolverResult solve(Graph graph, RawQuery rawQuery) {
        long startNanos = System.nanoTime();
        var stats = new SolverStats();
        var query = new QueryCompiler().compile(graph, rawQuery);
        var scorer = new UtilityScorer(query.objectives(), query.preference());
        var archive = ArchiveFactory.create(query.outputMode(), scorer);
        var deadline = Deadline.fromNowMillis(query.searchParameters().deadlineMillis());
        var cache = new MemoizationCache(query.searchParameters().cacheEnabled(), stats);
        var context = new SolverContext(deadline, stats, cache, scorer, new PathValidator(), new Random(query.searchParameters().seed()));
        SearchEngine engine = new EngineSelector().select(query);
        stats.put("selectedEngine", engine.name());
        stats.put("cacheEnabled", cache.enabled());
        stats.put("seed", query.searchParameters().seed());
        stats.put("threadCount", query.searchParameters().threadCount());

        SolverStatus status;
        String message;
        try {
            engine.solve(graph, query, archive, context);
            if (deadline.expired()) {
                status = SolverStatus.DEADLINE_EXPIRED;
                message = archive.size() == 0 ? "Deadline expired before a feasible path was found." : "Deadline expired; returning best-so-far.";
            } else if (archive.size() == 0) {
                status = stats.get("noPath") > 0 ? SolverStatus.NO_PATH : SolverStatus.NO_FEASIBLE_PATH;
                message = "No feasible candidate path was found.";
            } else {
                status = SolverStatus.OK;
                message = "OK";
            }
        } catch (RuntimeException ex) {
            stats.put("exception", ex.getClass().getName());
            stats.put("exceptionMessage", ex.getMessage());
            status = SolverStatus.ERROR;
            message = ex.getMessage();
        }

        stats.put("cacheSize", cache.size());
        stats.observeMemory();
        long runtimeMillis = (System.nanoTime() - startNanos) / 1_000_000L;
        stats.put("runtimeMillis", runtimeMillis);

        var routes = new ArrayList<RouteResult>();
        int rank = 1;
        for (var candidate : archive.results()) {
            routes.add(candidate.toRouteResult(rank++));
        }
        return new SolverResult(status, message, engine.name(), runtimeMillis, query, routes, new LinkedHashMap<>(stats.asMap()));
    }
}
