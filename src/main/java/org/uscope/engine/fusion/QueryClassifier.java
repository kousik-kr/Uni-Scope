package org.uscope.engine.fusion;

import org.uscope.core.metric.MetricDirection;
import org.uscope.core.query.CanonicalQuery;
import org.uscope.core.query.ExecutionMode;
import org.uscope.core.query.QueryPolicy;

import java.util.Set;
import java.util.stream.Collectors;

public final class QueryClassifier {
    public Classification classify(CanonicalQuery query) {
        int objectiveCount = query.objectives().size();
        int resourceCount = query.resources().isEmpty() ? query.constraints().size() : query.resources().size();
        return new Classification(
                objectiveCount <= 1 ? ObjectiveCount.SINGLE_OBJECTIVE : ObjectiveCount.MULTI_OBJECTIVE,
                resourceCount <= 1 ? ResourceCount.SINGLE_RESOURCE : ResourceCount.MULTI_RESOURCE,
                objectiveDirection(query),
                PolicyCategory.valueOf(query.policy().type().name()),
                executionMode(query.policy())
        );
    }

    private static ObjectiveDirection objectiveDirection(CanonicalQuery query) {
        Set<MetricDirection> directions = query.objectives().stream()
                .map(objective -> objective.direction() == null ? MetricDirection.MAX : objective.direction())
                .collect(Collectors.toSet());
        if (directions.size() > 1) {
            return ObjectiveDirection.MIXED;
        }
        if (directions.contains(MetricDirection.MIN)) {
            return ObjectiveDirection.ALL_MIN;
        }
        return ObjectiveDirection.ALL_MAX;
    }

    private static ExecutionModeCategory executionMode(QueryPolicy policy) {
        return policy.executionMode() == ExecutionMode.ADAPTIVE_ANYTIME
                ? ExecutionModeCategory.ADAPTIVE_ANYTIME
                : ExecutionModeCategory.EXACT_SAFE;
    }

    public record Classification(ObjectiveCount objectiveCount,
                                 ResourceCount resourceCount,
                                 ObjectiveDirection objectiveDirection,
                                 PolicyCategory policy,
                                 ExecutionModeCategory executionMode) {
    }

    public enum ObjectiveCount {
        SINGLE_OBJECTIVE,
        MULTI_OBJECTIVE
    }

    public enum ResourceCount {
        SINGLE_RESOURCE,
        MULTI_RESOURCE
    }

    public enum ObjectiveDirection {
        ALL_MIN,
        ALL_MAX,
        MIXED
    }

    public enum PolicyCategory {
        WEIGHTED,
        LEXICOGRAPHIC,
        TOP_K,
        PARETO
    }

    public enum ExecutionModeCategory {
        EXACT_SAFE,
        ADAPTIVE_ANYTIME
    }
}
