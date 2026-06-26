package org.uscope.engine.interval;

import org.uscope.archive.CandidateArchive;
import org.uscope.core.graph.Graph;
import org.uscope.core.query.CanonicalQuery;
import org.uscope.engine.SearchEngine;
import org.uscope.engine.SolverContext;
import org.uscope.engine.point.PointTDEdgePivotEngine;

import java.util.LinkedHashSet;

public final class IntervalBidirectionalEngine implements SearchEngine {
    @Override
    public String name() {
        return "INTERVAL_BIDIRECTIONAL";
    }

    @Override
    public void solve(Graph graph, CanonicalQuery query, CandidateArchive archive, SolverContext context) {
        var samples = new LinkedHashSet<Double>();
        samples.add(query.departureStart());
        samples.add((query.departureStart() + query.departureEnd()) / 2.0);
        samples.add(query.departureEnd());
        var pointEngine = new PointTDEdgePivotEngine();
        for (double departure : samples) {
            if (context.deadline().expired()) {
                return;
            }
            pointEngine.solve(graph, query.withPointDeparture(departure), archive, context);
        }

        if (graph.edgeCount() <= 10_000 && !context.deadline().expired()) {
            var state = new SharedFrontierState();
            new ForwardFrontierSearch(graph, query, state, context.stats()).run();
            new BackwardFrontierSearch(graph, query, state, context.stats()).run();
            new LabelPairMerger().merge(graph, query, state, archive, context, name());
            context.stats().put("intervalIntersections", state.intersections().size());
            context.stats().put("forwardLabels", state.forwardLabelCount());
            context.stats().put("backwardLabels", state.backwardLabelCount());
        }
    }
}
