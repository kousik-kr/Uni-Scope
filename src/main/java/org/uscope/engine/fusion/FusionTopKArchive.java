package org.uscope.engine.fusion;

import org.uscope.archive.CandidateArchive;
import org.uscope.archive.CandidatePath;
import org.uscope.archive.TopKArchive;
import org.uscope.archive.UtilityScorer;

import java.util.List;
import java.util.Optional;

public final class FusionTopKArchive implements CandidateArchive {
    private final TopKArchive delegate;

    public FusionTopKArchive(UtilityScorer scorer, int k) {
        this.delegate = new TopKArchive(scorer, k);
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
