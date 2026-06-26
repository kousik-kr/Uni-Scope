package org.uscope.core.function;

import java.util.LinkedHashMap;
import java.util.Map;

public record ApproximationMetadata(int originalBreakpoints, int compressedBreakpoints, double tolerance, double maxError) {
    public Map<String, Object> asMap() {
        var map = new LinkedHashMap<String, Object>();
        map.put("originalBreakpoints", originalBreakpoints);
        map.put("compressedBreakpoints", compressedBreakpoints);
        map.put("tolerance", tolerance);
        map.put("maxError", maxError);
        return map;
    }
}
