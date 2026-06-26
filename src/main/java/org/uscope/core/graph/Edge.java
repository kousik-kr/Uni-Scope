package org.uscope.core.graph;

import java.util.LinkedHashMap;
import java.util.Map;

public record Edge(long id, long from, long to, EdgeAttributes attributes) {
    public Edge {
        if (attributes == null) {
            attributes = EdgeAttributes.empty();
        }
    }

    public Map<String, Object> asMap() {
        var map = new LinkedHashMap<String, Object>();
        map.put("id", id);
        map.put("from", from);
        map.put("to", to);
        map.put("metrics", attributes.asMap());
        return map;
    }
}
