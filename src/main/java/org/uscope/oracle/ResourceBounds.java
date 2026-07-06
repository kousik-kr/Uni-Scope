package org.uscope.oracle;

import org.uscope.core.metric.MetricId;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class ResourceBounds {
    private final Map<MetricId, Map<Long, Double>> lowerBounds;
    private final Map<Long, Double> latestDeparture;
    private final boolean latestDeparturePruningEnabled;
    private final String latestDepartureStatus;

    public ResourceBounds(Map<MetricId, Map<Long, Double>> lowerBounds, Map<Long, Double> latestDeparture) {
        this(lowerBounds, latestDeparture, latestDeparture != null && !latestDeparture.isEmpty(), "unspecified");
    }

    public ResourceBounds(Map<MetricId, Map<Long, Double>> lowerBounds, Map<Long, Double> latestDeparture,
                          boolean latestDeparturePruningEnabled, String latestDepartureStatus) {
        var lb = new HashMap<MetricId, Map<Long, Double>>();
        if (lowerBounds != null) {
            lowerBounds.forEach((metric, table) -> lb.put(metric, Map.copyOf(table)));
        }
        this.lowerBounds = Collections.unmodifiableMap(lb);
        this.latestDeparture = latestDeparture == null ? Map.of() : Map.copyOf(latestDeparture);
        this.latestDeparturePruningEnabled = latestDeparturePruningEnabled && !this.latestDeparture.isEmpty();
        this.latestDepartureStatus = latestDepartureStatus == null ? "unspecified" : latestDepartureStatus;
    }

    public double lowerBound(MetricId metric, long node) {
        return lowerBounds.getOrDefault(metric, Map.of()).getOrDefault(node, Double.POSITIVE_INFINITY);
    }

    public boolean hasLatestDeparture() {
        return latestDeparturePruningEnabled;
    }

    public double latestDeparture(long node) {
        if (!latestDeparturePruningEnabled) {
            return Double.POSITIVE_INFINITY;
        }
        return latestDeparture.getOrDefault(node, Double.POSITIVE_INFINITY);
    }

    public String latestDepartureStatus() {
        return latestDepartureStatus;
    }
}
