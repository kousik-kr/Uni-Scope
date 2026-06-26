package org.uscope.engine;

import org.uscope.archive.CandidateArchive;
import org.uscope.core.graph.Graph;
import org.uscope.core.query.CanonicalQuery;

public interface SearchEngine {
    String name();

    void solve(Graph graph, CanonicalQuery query, CandidateArchive archive, SolverContext context);
}
