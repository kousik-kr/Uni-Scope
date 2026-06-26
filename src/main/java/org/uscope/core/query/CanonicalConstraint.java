package org.uscope.core.query;

import org.uscope.core.metric.MetricId;

import java.util.LinkedHashMap;
import java.util.Map;

public record CanonicalConstraint(MetricId metric, double upperBound, ConstraintSpec sourceSpec) {
    public CanonicalConstraint {
        if (metric == null) {
            throw new IllegalArgumentException("Constraint metric must not be null.");
        }
    }

    public Map<String, Object> asMap() {
        var map = new LinkedHashMap<String, Object>();
        map.put("metric", metric.value());
        map.put("upperBound", upperBound);
        map.put("source", sourceSpec == null ? null : sourceSpec.asMap());
        return map;
    }
}
