package org.uscope.engine;

import org.uscope.archive.CandidatePath;
import org.uscope.core.graph.Graph;
import org.uscope.core.path.Path;
import org.uscope.core.query.CanonicalQuery;

public final class CandidateFactory {
    private CandidateFactory() {
    }

    public static boolean validateAndAdd(Graph graph, CanonicalQuery query, Path path, double departureTime,
                                         String engineName, org.uscope.archive.CandidateArchive archive,
                                         SolverContext context) {
        var validation = context.validator().validate(graph, path, query, departureTime);
        if (!validation.valid()) {
            context.stats().increment("candidatesRejected");
            context.stats().increment("constraintRejections");
            return false;
        }
        double utility = context.scorer().score(validation.evaluation().objectives());
        var benefits = context.scorer().normalizedBenefits(validation.evaluation().objectives());
        var candidate = new CandidatePath(path, validation.evaluation(), utility, benefits, validation.slacks(), engineName);
        context.stats().increment("candidatesGenerated");
        boolean added = archive.tryAdd(candidate);
        if (added) {
            context.stats().increment("candidatesAccepted");
        }
        return added;
    }
}
