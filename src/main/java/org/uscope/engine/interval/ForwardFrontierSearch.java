package org.uscope.engine.interval;

import org.uscope.core.function.ConstantFunction;
import org.uscope.core.graph.Graph;
import org.uscope.core.path.Path;
import org.uscope.core.query.CanonicalQuery;
import org.uscope.runtime.SolverStats;

import java.util.ArrayList;
import java.util.List;

public final class ForwardFrontierSearch implements Runnable {
    private final Graph graph;
    private final CanonicalQuery query;
    private final SharedFrontierState state;
    private final SolverStats stats;

    public ForwardFrontierSearch(Graph graph, CanonicalQuery query, SharedFrontierState state, SolverStats stats) {
        this.graph = graph;
        this.query = query;
        this.state = state;
        this.stats = stats;
    }

    @Override
    public void run() {
        expand(query.source(), new ArrayList<>(), 0, false);
    }

    private void expand(long node, List<org.uscope.core.graph.Edge> prefix, int depth, boolean extra) {
        Path path = prefix.isEmpty() ? new Path(List.of()) : new Path(prefix);
        state.addForward(new IntervalLabel(node, query.departureStart(), query.departureEnd(),
                new ConstantFunction(query.departureStart()), new ConstantFunction(0.0), new ConstantFunction(0.0),
                path, extra, 1, 0.0));
        stats.increment("generatedLabels");
        if (depth >= Math.max(1, query.searchParameters().recursionDepth() + 1)) {
            return;
        }
        for (var edge : graph.outgoing(node)) {
            if (prefix.stream().anyMatch(e -> e.to() == edge.to() || e.from() == edge.to())) {
                stats.increment("prunedLabels");
                continue;
            }
            var next = new ArrayList<>(prefix);
            next.add(edge);
            expand(edge.to(), next, depth + 1, extra || depth > 0);
        }
    }
}
