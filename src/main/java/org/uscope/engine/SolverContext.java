package org.uscope.engine;

import org.uscope.archive.UtilityScorer;
import org.uscope.core.path.PathValidator;
import org.uscope.runtime.Deadline;
import org.uscope.runtime.MemoizationCache;
import org.uscope.runtime.SolverStats;

import java.util.Random;

public record SolverContext(
        Deadline deadline,
        SolverStats stats,
        MemoizationCache cache,
        UtilityScorer scorer,
        PathValidator validator,
        Random random
) {
}
