package org.uscope.core.result;

import org.uscope.core.query.CanonicalQuery;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record SolverResult(
        SolverStatus status,
        String message,
        String engine,
        long runtimeMillis,
        CanonicalQuery query,
        List<RouteResult> routes,
        Map<String, Object> stats
) {
    public Map<String, Object> asMap() {
        var map = new LinkedHashMap<String, Object>();
        map.put("status", status.name());
        map.put("message", message);
        map.put("engine", engine);
        map.put("runtimeMillis", runtimeMillis);
        map.put("query", query == null ? null : query.asMap());
        map.put("routes", routes.stream().map(RouteResult::asMap).toList());
        map.put("stats", stats);
        return map;
    }
}
