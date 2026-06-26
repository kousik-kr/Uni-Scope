package org.uscope.core.graph;

import org.uscope.core.function.ConstantFunction;
import org.uscope.core.function.TimeFunction;
import org.uscope.core.metric.MetricId;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class EdgeAttributes {
    private final Map<MetricId, TimeFunction> functions;

    public EdgeAttributes(Map<MetricId, TimeFunction> functions) {
        var copy = new LinkedHashMap<MetricId, TimeFunction>();
        if (functions != null) {
            functions.forEach((metric, function) -> {
                if (metric == null || function == null) {
                    throw new IllegalArgumentException("Edge attributes cannot contain null metrics/functions.");
                }
                copy.put(metric, function);
            });
        }
        this.functions = Map.copyOf(copy);
    }

    public static EdgeAttributes empty() {
        return new EdgeAttributes(Map.of());
    }

    public static EdgeAttributes ofConstant(MetricId metric, double value) {
        return empty().with(metric, new ConstantFunction(value));
    }

    public Optional<TimeFunction> get(MetricId metric) {
        return Optional.ofNullable(functions.get(metric));
    }

    public TimeFunction getOrDefault(MetricId metric, TimeFunction defaultFunction) {
        return functions.getOrDefault(metric, defaultFunction);
    }

    public double value(MetricId metric, double time) {
        TimeFunction function = functions.get(metric);
        return function == null ? 0.0 : function.valueAt(time);
    }

    public EdgeAttributes with(MetricId metric, TimeFunction function) {
        var copy = new LinkedHashMap<>(functions);
        copy.put(metric, function);
        return new EdgeAttributes(copy);
    }

    public Map<MetricId, TimeFunction> functions() {
        return functions;
    }

    public Map<String, Object> asMap() {
        var map = new LinkedHashMap<String, Object>();
        functions.forEach((metric, function) -> {
            var entry = new LinkedHashMap<String, Object>();
            entry.put("type", function.type());
            entry.put("domainStart", function.domainStart());
            entry.put("domainEnd", function.domainEnd());
            var breakpoints = function.breakpoints().stream()
                    .map(p -> java.util.List.of(p.time(), p.value()))
                    .toList();
            entry.put("breakpoints", breakpoints);
            map.put(metric.value(), entry);
        });
        return map;
    }
}
