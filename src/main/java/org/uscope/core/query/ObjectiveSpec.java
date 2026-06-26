package org.uscope.core.query;

import org.uscope.core.metric.MetricDirection;
import org.uscope.core.metric.MetricId;
import org.uscope.runtime.SimpleJson;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.OptionalDouble;

public record ObjectiveSpec(MetricId metric, MetricDirection direction, double weight, Double min, Double max) {
    public ObjectiveSpec {
        if (metric == null) {
            throw new IllegalArgumentException("Objective metric must not be null.");
        }
        if (direction == null) {
            direction = MetricDirection.MAX;
        }
        if (Double.isNaN(weight)) {
            throw new IllegalArgumentException("Objective weight must not be NaN.");
        }
    }

    public static ObjectiveSpec from(Object raw) {
        Map<String, Object> map = SimpleJson.asObject(raw, "objective");
        MetricId metric = MetricId.of(SimpleJson.string(map, "metric", "score"));
        MetricDirection direction = MetricDirection.parse(SimpleJson.string(map, "direction", "MAX"));
        double weight = SimpleJson.doubleValue(map, "weight", 1.0);
        Double min = map.containsKey("min") ? SimpleJson.asDouble(map.get("min"), "objective min") : null;
        Double max = map.containsKey("max") ? SimpleJson.asDouble(map.get("max"), "objective max") : null;
        return new ObjectiveSpec(metric, direction, weight, min, max);
    }

    public OptionalDouble minValue() {
        return min == null ? OptionalDouble.empty() : OptionalDouble.of(min);
    }

    public OptionalDouble maxValue() {
        return max == null ? OptionalDouble.empty() : OptionalDouble.of(max);
    }

    public Map<String, Object> asMap() {
        var map = new LinkedHashMap<String, Object>();
        map.put("metric", metric.value());
        map.put("direction", direction.name());
        map.put("weight", weight);
        if (min != null) {
            map.put("min", min);
        }
        if (max != null) {
            map.put("max", max);
        }
        return map;
    }
}
