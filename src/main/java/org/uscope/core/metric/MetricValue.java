package org.uscope.core.metric;

public record MetricValue(MetricId metric, double value) {
    public MetricValue {
        if (metric == null) {
            throw new IllegalArgumentException("Metric must not be null.");
        }
        if (Double.isNaN(value)) {
            throw new IllegalArgumentException("Metric value must not be NaN.");
        }
    }
}
