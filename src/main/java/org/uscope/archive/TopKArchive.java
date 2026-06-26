package org.uscope.archive;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class TopKArchive implements CandidateArchive {
    private final UtilityScorer scorer;
    private final int k;
    private final ArrayList<CandidatePath> candidates = new ArrayList<>();

    public TopKArchive(UtilityScorer scorer, int k) {
        this.scorer = scorer;
        this.k = Math.max(1, k);
    }

    @Override
    public synchronized boolean tryAdd(CandidatePath candidate) {
        if (candidate == null) {
            return false;
        }
        candidates.add(candidate);
        candidates.sort(scorer.comparator());
        while (candidates.size() > k) {
            candidates.removeLast();
        }
        return candidates.contains(candidate);
    }

    @Override
    public synchronized Optional<CandidatePath> best() {
        return candidates.isEmpty() ? Optional.empty() : Optional.of(candidates.getFirst());
    }

    @Override
    public synchronized List<CandidatePath> results() {
        return List.copyOf(candidates);
    }

    @Override
    public synchronized int size() {
        return candidates.size();
    }
}
