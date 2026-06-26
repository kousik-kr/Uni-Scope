package org.uscope.core.graph;

import java.util.LinkedHashMap;
import java.util.Map;

public record Node(long id, double x, double y) {
    public Map<String, Object> asMap() {
        var map = new LinkedHashMap<String, Object>();
        map.put("id", id);
        map.put("x", x);
        map.put("y", y);
        return map;
    }
}
