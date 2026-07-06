package org.uscope.core.query;

import org.uscope.core.metric.MetricId;
import org.uscope.runtime.SimpleJson;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record RawQuery(
        String queryId,
        long source,
        long target,
        DepartureSpec departure,
        List<ConstraintSpec> constraints,
        List<ResourceSpec> resources,
        List<ObjectiveSpec> objectives,
        PreferenceModel preference,
        OutputMode outputMode,
        QueryPolicy policy,
        SearchParameters searchParameters,
        boolean intervalFieldsPresent,
        boolean ignoreIntervalFieldsForFusion,
        Map<String, Object> extra
) {
    public RawQuery {
        constraints = List.copyOf(constraints == null ? List.of() : constraints);
        resources = List.copyOf(resources == null ? List.of() : resources);
        objectives = List.copyOf(objectives == null || objectives.isEmpty()
                ? List.of(new ObjectiveSpec(MetricId.SCORE, org.uscope.core.metric.MetricDirection.MAX, 1.0, null, 0.0, null))
                : objectives);
        extra = Map.copyOf(extra == null ? Map.of() : extra);
        if (departure == null) {
            departure = DepartureSpec.point(0.0);
        }
        if (preference == null) {
            preference = PreferenceModel.weightedSum();
        }
        if (outputMode == null) {
            outputMode = OutputMode.best();
        }
        if (policy == null) {
            policy = QueryPolicy.defaults();
        }
        if (searchParameters == null) {
            searchParameters = SearchParameters.defaults();
        }
    }

    public static RawQuery fromJson(Path path) throws IOException {
        return fromMap(SimpleJson.parseObject(path));
    }

    public static RawQuery fromMap(Map<String, Object> map) {
        String id = SimpleJson.string(map, "queryId", SimpleJson.string(map, "id", "query"));
        long source = SimpleJson.longValue(map, "source", SimpleJson.longValue(map, "origin", -1L));
        long target = SimpleJson.longValue(map, "target", SimpleJson.longValue(map, "destination", -1L));
        if (source < 0 || target < 0) {
            throw new IllegalArgumentException("Query must include source and target node ids.");
        }
        Object rawDeparture = map.get("departure");
        boolean intervalFieldsPresent = hasIntervalFields(map, rawDeparture);
        boolean ignoreIntervalFieldsForFusion = SimpleJson.booleanValue(map, "ignoreIntervalFieldsForFusion",
                SimpleJson.booleanValue(map, "ignoreIntervalFields", false));
        DepartureSpec departure = departureFromMap(map, rawDeparture);

        var constraints = new ArrayList<ConstraintSpec>();
        Object rawConstraints = map.get("constraints");
        if (rawConstraints instanceof List<?> list) {
            for (Object item : list) {
                constraints.add(ConstraintSpec.from(item));
            }
        } else if (map.containsKey("budget")) {
            var budget = new LinkedHashMap<String, Object>();
            budget.put("metric", "travel_time");
            budget.put("expression", "ABSOLUTE");
            budget.put("value", map.get("budget"));
            constraints.add(ConstraintSpec.from(budget));
        }

        var resources = new ArrayList<ResourceSpec>();
        Object rawResources = map.get("resources");
        if (rawResources instanceof List<?> list) {
            for (Object item : list) {
                resources.add(ResourceSpec.from(item));
            }
        }

        var objectives = new ArrayList<ObjectiveSpec>();
        Object rawObjectives = map.get("objectives");
        if (rawObjectives instanceof List<?> list) {
            for (Object item : list) {
                objectives.add(ObjectiveSpec.from(item));
            }
        } else if (rawObjectives instanceof Map<?, ?>) {
            objectives.add(ObjectiveSpec.from(rawObjectives));
        }

        PreferenceModel preference = PreferenceModel.from(map.get("preference"));
        OutputMode outputMode = OutputMode.from(map.get("outputMode"));
        if (map.containsKey("output_mode")) {
            outputMode = OutputMode.from(map.get("output_mode"));
        }
        SearchParameters search = SearchParameters.from(map.get("searchParameters"));
        if (map.containsKey("search")) {
            search = SearchParameters.from(map.get("search"));
        }
        QueryPolicy policy = QueryPolicy.from(map.get("policy"), preference, outputMode, search);
        var extra = new LinkedHashMap<String, Object>(map);
        extra.keySet().removeAll(List.of("queryId", "id", "source", "origin", "target", "destination", "departure",
                "constraints", "budget", "resources", "objectives", "preference", "policy", "outputMode", "output_mode",
                "searchParameters", "search", "ignoreIntervalFieldsForFusion", "ignoreIntervalFields"));
        if (resources.isEmpty()) {
            for (var constraint : constraints) {
                resources.add(new ResourceSpec(constraint.metric(), constraint.value(), constraint));
            }
        }
        return new RawQuery(id, source, target, departure, constraints, resources, objectives, preference, outputMode,
                policy, search, intervalFieldsPresent, ignoreIntervalFieldsForFusion, extra);
    }

    private static DepartureSpec departureFromMap(Map<String, Object> map, Object rawDeparture) {
        if (rawDeparture != null) {
            return DepartureSpec.from(rawDeparture);
        }
        if (map.containsKey("t_dep")) {
            return DepartureSpec.point(SimpleJson.asDouble(map.get("t_dep"), "t_dep"));
        }
        if (map.containsKey("departureTime")) {
            return DepartureSpec.point(SimpleJson.asDouble(map.get("departureTime"), "departureTime"));
        }
        if (map.containsKey("departureStart") || map.containsKey("departureEnd")) {
            double start = SimpleJson.doubleValue(map, "departureStart", SimpleJson.doubleValue(map, "startTime", 0.0));
            double end = SimpleJson.doubleValue(map, "departureEnd", SimpleJson.doubleValue(map, "endTime", start));
            return new DepartureSpec(start == end ? DepartureSpec.Type.POINT : DepartureSpec.Type.INTERVAL, start, end);
        }
        if (map.containsKey("startTime") || map.containsKey("endTime")) {
            double start = SimpleJson.doubleValue(map, "startTime", 0.0);
            double end = SimpleJson.doubleValue(map, "endTime", start);
            return new DepartureSpec(start == end ? DepartureSpec.Type.POINT : DepartureSpec.Type.INTERVAL, start, end);
        }
        Object window = map.get("window");
        if (window instanceof List<?> list && list.size() >= 2) {
            double start = SimpleJson.asDouble(list.get(0), "window start");
            double end = SimpleJson.asDouble(list.get(1), "window end");
            return new DepartureSpec(start == end ? DepartureSpec.Type.POINT : DepartureSpec.Type.INTERVAL, start, end);
        }
        return DepartureSpec.point(0.0);
    }

    private static boolean hasIntervalFields(Map<String, Object> map, Object rawDeparture) {
        if (map.containsKey("departureStart") || map.containsKey("departureEnd")
                || map.containsKey("startTime") || map.containsKey("endTime")
                || map.containsKey("window") || map.containsKey("departureWindow")) {
            return true;
        }
        if (rawDeparture instanceof Map<?, ?> rawMap) {
            @SuppressWarnings("unchecked")
            Map<String, Object> departure = (Map<String, Object>) rawMap;
            String type = SimpleJson.string(departure, "type", "");
            if ("INTERVAL".equalsIgnoreCase(type) || "WINDOW".equalsIgnoreCase(type)) {
                return true;
            }
            return (departure.containsKey("start") || departure.containsKey("startTime"))
                    && (departure.containsKey("end") || departure.containsKey("endTime"))
                    && !departure.containsKey("time");
        }
        return false;
    }
}
