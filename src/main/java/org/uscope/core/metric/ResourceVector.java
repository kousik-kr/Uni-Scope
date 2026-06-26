package org.uscope.core.metric;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

public final class ResourceVector {
    private final Map<MetricId, Double> values;

    public ResourceVector(Map<MetricId, Double> values) {
        var copy = new TreeMap<MetricId, Double>();
        if (values != null) {
            values.forEach((metric, value) -> {
                if (metric == null || value == null || Double.isNaN(value)) {
                    throw new IllegalArgumentException("Resource vector contains an invalid entry.");
                }
                copy.put(metric, value);
            });
        }
        this.values = Collections.unmodifiableMap(copy);
    }

    public static ResourceVector empty() {
        return new ResourceVector(Map.of());
    }

    public static ResourceVector of(MetricId metric, double value) {
        return empty().with(metric, value);
    }

    public double get(MetricId metric) {
        return values.getOrDefault(metric, 0.0);
    }

    public boolean contains(MetricId metric) {
        return values.containsKey(metric);
    }

    public ResourceVector with(MetricId metric, double value) {
        var copy = new LinkedHashMap<>(values);
        copy.put(metric, value);
        return new ResourceVector(copy);
    }

    public ResourceVector add(MetricId metric, double value) {
        return with(metric, get(metric) + value);
    }

    public ResourceVector add(ResourceVector other) {
        var copy = new LinkedHashMap<>(values);
        other.values.forEach((metric, value) -> copy.merge(metric, value, Double::sum));
        return new ResourceVector(copy);
    }

    public int compare(MetricId metric, MetricDirection direction, ResourceVector other) {
        int cmp = Double.compare(get(metric), other.get(metric));
        return direction == MetricDirection.MAX ? cmp : -cmp;
    }

    public Map<MetricId, Double> asMap() {
        return values;
    }

    public Map<String, Object> asStringMap() {
        var map = new LinkedHashMap<String, Object>();
        values.forEach((metric, value) -> map.put(metric.value(), value));
        return map;
    }

    @Override
    public String toString() {
        return asStringMap().toString();
    }
}
