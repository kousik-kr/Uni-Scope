package org.uscope.engine;

import org.uscope.core.query.CanonicalQuery;
import org.uscope.engine.interval.IntervalBidirectionalEngine;
import org.uscope.engine.point.PointTDEdgePivotEngine;

import java.util.Locale;

public final class EngineSelector {
    public SearchEngine select(CanonicalQuery query) {
        String explicit = query.searchParameters().engine().toUpperCase(Locale.ROOT);
        return switch (explicit) {
            case "BASELINE", "MIN_COST", "MINCOST" -> new MinCostBaselineEngine();
            case "STATIC", "SPATIAL_RG", "STATIC_RECURSIVE" -> new StaticRecursiveEngine();
            case "POINT_TD", "PC_MAX", "POINT" -> new PointTDEdgePivotEngine();
            case "INTERVAL", "BISCOPE", "INTERVAL_BIDIRECTIONAL" -> new IntervalBidirectionalEngine();
            default -> query.isPointDeparture() ? new PointTDEdgePivotEngine() : new IntervalBidirectionalEngine();
        };
    }
}
