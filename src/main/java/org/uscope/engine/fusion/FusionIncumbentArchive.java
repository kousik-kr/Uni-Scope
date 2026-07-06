package org.uscope.engine.fusion;

import org.uscope.archive.BestCandidateArchive;
import org.uscope.archive.CandidateArchive;
import org.uscope.archive.CandidatePath;
import org.uscope.archive.UtilityScorer;

import java.util.List;
import java.util.Optional;

public final class FusionIncumbentArchive implements CandidateArchive {
    private final BestCandidateArchive delegate;

    public FusionIncumbentArchive(UtilityScorer scorer) {
        this.delegate = new BestCandidateArchive(scorer);
    }

    @Override
    public boolean tryAdd(CandidatePath candidate) {
        return FusionArchiveSupport.isFeasible(candidate) && delegate.tryAdd(candidate);
    }

    @Override
    public Optional<CandidatePath> best() {
        return delegate.best();
    }

    @Override
    public List<CandidatePath> results() {
        return delegate.results();
    }

    @Override
    public int size() {
        return delegate.size();
    }
}
