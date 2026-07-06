package org.uscope.core.query;

import org.uscope.core.metric.MetricId;
import org.uscope.runtime.SimpleJson;

import java.util.LinkedHashMap;
import java.util.Map;

public record ResourceSpec(MetricId metric, double upperBound, ConstraintSpec sourceSpec) {
    public ResourceSpec {
        if (metric == null) {
            throw new IllegalArgumentException("Resource metric must not be null.");
        }
    }

    public static ResourceSpec from(Object raw) {
        Map<String, Object> map = SimpleJson.asObject(raw, "resource");
        MetricId metric = MetricId.of(SimpleJson.string(map, "metric", "travel_time"));
        double upperBound = SimpleJson.doubleValue(map, "upperBound", SimpleJson.doubleValue(map, "value", Double.POSITIVE_INFINITY));
        ConstraintSpec source = map.containsKey("source") ? ConstraintSpec.from(map.get("source")) : null;
        return new ResourceSpec(metric, upperBound, source);
    }

    public Map<String, Object> asMap() {
        var map = new LinkedHashMap<String, Object>();
        map.put("metric", metric.value());
        map.put("upperBound", upperBound);
        map.put("source", sourceSpec == null ? null : sourceSpec.asMap());
        return map;
    }
}