package org.uscope.archive;

import org.uscope.core.path.Path;
import org.uscope.core.path.PathEvaluation;
import org.uscope.core.result.ConstraintSlack;
import org.uscope.core.result.RouteResult;

import java.util.List;
import java.util.Map;

public record CandidatePath(
        Path path,
        PathEvaluation evaluation,
        double utility,
        Map<String, Double> normalizedBenefits,
        List<ConstraintSlack> constraints,
        String engine
) {
    public RouteResult toRouteResult(int rank) {
        return new RouteResult(rank, path, evaluation, utility, normalizedBenefits, constraints, engine);
    }
}
