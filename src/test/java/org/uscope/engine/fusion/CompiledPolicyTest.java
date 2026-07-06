package org.uscope.engine.fusion;

import org.junit.jupiter.api.Test;
import org.uscope.core.metric.MetricDirection;
import org.uscope.core.metric.MetricId;
import org.uscope.core.metric.ObjectiveVector;
import org.uscope.core.metric.ResourceVector;
import org.uscope.core.query.ObjectiveSpec;
import org.uscope.core.query.QueryPolicy;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompiledPolicyTest {
    @Test
    void weightedPolicyPrefersHigherUtility() {
        var policy = new CompiledPolicy(QueryPolicy.defaults(), List.of(
                new ObjectiveSpec(MetricId.SCORE, MetricDirection.MAX, 2.0, null, 0.0, 10.0),
                new ObjectiveSpec(MetricId.RISK, MetricDirection.MIN, 1.0, null, 0.0, 10.0)
        ));
        var left = new FusionLabel(1, 1.0, ResourceVector.empty(), new ObjectiveVector(java.util.Map.of(MetricId.SCORE, 9.0, MetricId.RISK, 2.0)), null, Set.of(1L), 0, false);
        var right = new FusionLabel(1, 2.0, ResourceVector.empty(), new ObjectiveVector(java.util.Map.of(MetricId.SCORE, 7.0, MetricId.RISK, 5.0)), null, Set.of(1L), 0, false);
        assertTrue(policy.compare(left, right) < 0);
    }

    @Test
    void lexicographicPolicyRespectsPriorityOrder() {
        var policy = new CompiledPolicy(new QueryPolicy(QueryPolicy.PolicyType.LEXICOGRAPHIC, org.uscope.core.query.ExecutionMode.EXACT_SAFE, 0, 0.0, 0L, 1), List.of(
                new ObjectiveSpec(MetricId.SCORE, MetricDirection.MAX, 1.0, 0, 0.0, 10.0),
                new ObjectiveSpec(MetricId.RISK, MetricDirection.MIN, 1.0, 1, 0.0, 10.0)
        ));
        var betterPrimary = new FusionLabel(1, 1.0, ResourceVector.empty(), new ObjectiveVector(java.util.Map.of(MetricId.SCORE, 8.0, MetricId.RISK, 9.0)), null, Set.of(1L), 0, false);
        var betterSecondary = new FusionLabel(1, 1.0, ResourceVector.empty(), new ObjectiveVector(java.util.Map.of(MetricId.SCORE, 6.0, MetricId.RISK, 1.0)), null, Set.of(1L), 0, false);
        assertTrue(policy.compare(betterPrimary, betterSecondary) < 0);
        assertFalse(policy.dominatesObjectives(betterSecondary, betterPrimary));
    }
}