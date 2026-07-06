package org.uscope.engine.fusion;

import org.junit.jupiter.api.Test;
import org.uscope.core.query.CanonicalConstraint;
import org.uscope.core.query.CanonicalQuery;
import org.uscope.core.query.QueryPolicy;
import org.uscope.core.query.SearchParameters;
import org.uscope.engine.EngineSelector;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FusionRoutingTest {
    @Test
    void explicitFusionQueryRoutesToFusionEngine() {
        var query = new CanonicalQuery(
                "q",
                1,
                2,
                0.0,
                0.0,
                org.uscope.core.metric.MetricId.TRAVEL_TIME,
            java.util.List.<CanonicalConstraint>of(),
            java.util.List.of(),
            java.util.List.of(),
                org.uscope.core.query.PreferenceModel.weightedSum(),
                org.uscope.core.query.OutputMode.best(),
                new QueryPolicy(QueryPolicy.PolicyType.WEIGHTED, org.uscope.core.query.ExecutionMode.AUTO, 0, 0.0, 0L, 1),
                new SearchParameters("FUSION", 0, 1, 1, 1, 1L, 0L, 0.0, true, org.uscope.core.query.ExecutionMode.AUTO, 0, 0.0, 0L, 1)
        );
        assertEquals("FUSION", new EngineSelector().select(query).name());
    }
}