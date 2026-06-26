package org.uscope.core.query;

import org.uscope.core.metric.MetricId;
import org.uscope.runtime.SimpleJson;

import java.util.LinkedHashMap;
import java.util.Map;

public record ConstraintSpec(MetricId metric, BudgetExpression expression, double value) {
    public ConstraintSpec {
        if (metric == null) {
            throw new IllegalArgumentException("Constraint metric must not be null.");
        }
        if (expression == null) {
            expression = BudgetExpression.ABSOLUTE;
        }
    }

    public static ConstraintSpec from(Object raw) {
        Map<String, Object> map = SimpleJson.asObject(raw, "constraint");
        MetricId metric = MetricId.of(SimpleJson.string(map, "metric", "travel_time"));
        BudgetExpression expression = BudgetExpression.parse(SimpleJson.string(map, "expression", SimpleJson.string(map, "type", "ABSOLUTE")));
        double value = SimpleJson.doubleValue(map, "value", SimpleJson.doubleValue(map, "upperBound", Double.POSITIVE_INFINITY));
        return new ConstraintSpec(metric, expression, value);
    }

    public Map<String, Object> asMap() {
        var map = new LinkedHashMap<String, Object>();
        map.put("metric", metric.value());
        map.put("expression", expression.name());
        map.put("value", value);
        return map;
    }
}
