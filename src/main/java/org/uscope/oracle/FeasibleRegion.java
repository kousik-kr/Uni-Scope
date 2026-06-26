package org.uscope.oracle;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public record FeasibleRegion(Set<Long> nodes, Set<Long> edgeIds, Map<String, Object> stats) {
    public boolean containsNode(long nodeId) {
        return nodes.contains(nodeId);
    }

    public boolean containsEdge(long edgeId) {
        return edgeIds.contains(edgeId);
    }

    public Map<String, Object> asMap() {
        var map = new LinkedHashMap<String, Object>();
        map.put("nodeCount", nodes.size());
        map.put("edgeCount", edgeIds.size());
        map.put("stats", stats);
        return map;
    }
}
