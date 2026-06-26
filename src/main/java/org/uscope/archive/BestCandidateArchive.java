package org.uscope.archive;

import java.util.List;
import java.util.Optional;

public final class BestCandidateArchive implements CandidateArchive {
    private final UtilityScorer scorer;
    private CandidatePath best;

    public BestCandidateArchive(UtilityScorer scorer) {
        this.scorer = scorer;
    }

    @Override
    public synchronized boolean tryAdd(CandidatePath candidate) {
        if (candidate == null) {
            return false;
        }
        if (best == null || scorer.comparator().compare(candidate, best) < 0) {
            best = candidate;
            return true;
        }
        return false;
    }

    @Override
    public synchronized Optional<CandidatePath> best() {
        return Optional.ofNullable(best);
    }

    @Override
    public synchronized List<CandidatePath> results() {
        return best == null ? List.of() : List.of(best);
    }

    @Override
    public synchronized int size() {
        return best == null ? 0 : 1;
    }
}
