package org.uscope.archive;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class EpsilonParetoArchive implements CandidateArchive {
    private final UtilityScorer scorer;
    private final double epsilon;
    private final ArrayList<CandidatePath> frontier = new ArrayList<>();

    public EpsilonParetoArchive(UtilityScorer scorer, double epsilon) {
        this.scorer = scorer;
        this.epsilon = Math.max(0.0, epsilon);
    }

    @Override
    public synchronized boolean tryAdd(CandidatePath candidate) {
        if (candidate == null) {
            return false;
        }
        for (var existing : frontier) {
            if (scorer.epsilonDominates(existing, candidate, epsilon)) {
                return false;
            }
        }
        frontier.removeIf(existing -> scorer.epsilonDominates(candidate, existing, epsilon));
        frontier.add(candidate);
        frontier.sort(scorer.comparator());
        return true;
    }

    @Override
    public synchronized Optional<CandidatePath> best() {
        return frontier.isEmpty() ? Optional.empty() : Optional.of(frontier.getFirst());
    }

    @Override
    public synchronized List<CandidatePath> results() {
        return List.copyOf(frontier);
    }

    @Override
    public synchronized int size() {
        return frontier.size();
    }
}
