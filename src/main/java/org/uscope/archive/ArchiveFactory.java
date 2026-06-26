package org.uscope.archive;

import org.uscope.core.query.OutputMode;

public final class ArchiveFactory {
    private ArchiveFactory() {
    }

    public static CandidateArchive create(OutputMode outputMode, UtilityScorer scorer) {
        return switch (outputMode.type()) {
            case BEST -> new BestCandidateArchive(scorer);
            case TOP_K -> new TopKArchive(scorer, outputMode.k());
            case EPSILON_PARETO -> new EpsilonParetoArchive(scorer, outputMode.epsilon());
        };
    }
}
