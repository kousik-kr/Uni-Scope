package org.uscope.engine.interval;

import org.uscope.core.function.TimeFunction;
import org.uscope.core.path.Path;

import java.util.LinkedHashMap;
import java.util.Map;

public record IntervalLabel(
        long node,
        double domainStart,
        double domainEnd,
        TimeFunction arrivalOrDepartureFunction,
        TimeFunction resourceFunction,
        TimeFunction objectiveFunction,
        Path path,
        boolean extraExpansion,
        int breakpointCount,
        double approximationError
) {
    public boolean overlaps(IntervalLabel other) {
        return domainStart <= other.domainEnd && domainEnd >= other.domainStart;
    }

    public Map<String, Object> metadata() {
        var map = new LinkedHashMap<String, Object>();
        map.put("node", node);
        map.put("domainStart", domainStart);
        map.put("domainEnd", domainEnd);
        map.put("extraExpansion", extraExpansion);
        map.put("breakpointCount", breakpointCount);
        map.put("approximationError", approximationError);
        return map;
    }
}
