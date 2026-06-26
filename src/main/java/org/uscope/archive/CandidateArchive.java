package org.uscope.archive;

import java.util.List;
import java.util.Optional;

public interface CandidateArchive {
    boolean tryAdd(CandidatePath candidate);

    Optional<CandidatePath> best();

    List<CandidatePath> results();

    int size();
}
