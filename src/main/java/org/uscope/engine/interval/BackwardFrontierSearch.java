package org.uscope.engine.interval;

import org.uscope.core.function.ConstantFunction;
import org.uscope.core.graph.Graph;
import org.uscope.core.path.Path;
import org.uscope.core.query.CanonicalQuery;
import org.uscope.runtime.SolverStats;

import java.util.ArrayList;
import java.util.List;

public final class BackwardFrontierSearch implements Runnable {
    private final Graph graph;
    private final CanonicalQuery query;
    private final SharedFrontierState state;
    private final SolverStats stats;

    public BackwardFrontierSearch(Graph graph, CanonicalQuery query, SharedFrontierState state, SolverStats stats) {
        this.graph = graph;
        this.query = query;
        this.state = state;
        this.stats = stats;
    }

    @Override
    public void run() {
        expand(query.target(), new ArrayList<>(), 0, false);
    }

    private void expand(long node, List<org.uscope.core.graph.Edge> suffixForwardOrder, int depth, boolean extra) {
        Path path = suffixForwardOrder.isEmpty() ? new Path(List.of()) : new Path(suffixForwardOrder);
        state.addBackward(new IntervalLabel(node, query.departureStart(), query.departureEnd(),
                new ConstantFunction(query.departureEnd()), new ConstantFunction(0.0), new ConstantFunction(0.0),
                path, extra, 1, 0.0));
        stats.increment("generatedLabels");
        if (depth >= Math.max(1, query.searchParameters().recursionDepth() + 1)) {
            return;
        }
        for (var edge : graph.incoming(node)) {
            if (suffixForwardOrder.stream().anyMatch(e -> e.from() == edge.from() || e.to() == edge.from())) {
                stats.increment("prunedLabels");
                continue;
            }
            var next = new ArrayList<org.uscope.core.graph.Edge>();
            next.add(edge);
            next.addAll(suffixForwardOrder);
            expand(edge.from(), next, depth + 1, extra || depth > 0);
        }
    }
}
