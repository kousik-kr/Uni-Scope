package org.uscope.core.result;

import org.uscope.core.metric.MetricId;

import java.util.LinkedHashMap;
import java.util.Map;

public record ConstraintSlack(MetricId metric, double value, double upperBound, double slack) {
    public boolean feasible() {
        return slack >= -1e-9;
    }

    public Map<String, Object> asMap() {
        var map = new LinkedHashMap<String, Object>();
        map.put("metric", metric.value());
        map.put("value", value);
        map.put("upperBound", upperBound);
        map.put("slack", slack);
        map.put("feasible", feasible());
        return map;
    }
}
