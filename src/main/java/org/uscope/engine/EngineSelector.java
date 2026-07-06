package org.uscope.engine;

import java.util.Locale;

import org.uscope.core.query.CanonicalQuery;
import org.uscope.core.query.ExecutionMode;
import org.uscope.engine.fusion.FusionSearchEngine;
import org.uscope.engine.interval.IntervalBidirectionalEngine;
import org.uscope.engine.point.PointTDEdgePivotEngine;

public final class EngineSelector {
    public SearchEngine select(CanonicalQuery query) {
        String explicit = query.searchParameters().engine().toUpperCase(Locale.ROOT);
        return switch (explicit) {
            case "FUSION", "FIXED_DEPARTURE_TD_CPO", "FIXED_DEPARTURE_GENERALIZED_TD_CPO", "TD_CPO", "GENERALIZED_TD_CPO" -> new FusionSearchEngine();
            case "BASELINE", "MIN_COST", "MINCOST" -> new MinCostBaselineEngine();
            case "STATIC", "SPATIAL_RG", "STATIC_RECURSIVE" -> new StaticRecursiveEngine();
            case "POINT_TD", "PC_MAX", "POINT" -> new PointTDEdgePivotEngine();
            case "INTERVAL", "BISCOPE", "INTERVAL_BIDIRECTIONAL" -> new IntervalBidirectionalEngine();
            default -> query.policy().executionMode() != ExecutionMode.AUTO ? new FusionSearchEngine() : (query.isPointDeparture() ? new PointTDEdgePivotEngine() : new IntervalBidirectionalEngine());
        };
    }
}
