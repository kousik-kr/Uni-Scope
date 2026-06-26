package org.uscope.engine.interval;

import org.uscope.archive.CandidateArchive;
import org.uscope.core.graph.Edge;
import org.uscope.core.graph.Graph;
import org.uscope.core.path.Path;
import org.uscope.core.query.CanonicalQuery;
import org.uscope.engine.CandidateFactory;
import org.uscope.engine.SolverContext;

import java.util.ArrayList;

public final class LabelPairMerger {
    public void merge(Graph graph, CanonicalQuery query, SharedFrontierState state, CandidateArchive archive,
                      SolverContext context, String engineName) {
        for (long node : state.intersections()) {
            for (var forward : state.forward(node)) {
                for (var backward : state.backward(node)) {
                    if (!forward.overlaps(backward)) {
                        context.stats().increment("temporalMergeRejections");
                        continue;
                    }
                    var edges = new ArrayList<Edge>();
                    edges.addAll(forward.path().edges());
                    edges.addAll(backward.path().edges());
                    Path path;
                    try {
                        path = new Path(edges);
                    } catch (IllegalArgumentException ex) {
                        context.stats().increment("mergeRejections");
                        continue;
                    }
                    if (path.isEmpty() || !path.isLoopless()) {
                        context.stats().increment("loopRejections");
                        continue;
                    }
                    CandidateFactory.validateAndAdd(graph, query.withPointDeparture(query.departureStart()), path,
                            query.departureStart(), engineName, archive, context);
                }
            }
        }
    }
}
