package org.uscope.core.path;

import org.uscope.core.metric.ObjectiveVector;
import org.uscope.core.metric.ResourceVector;

import java.util.LinkedHashMap;
import java.util.Map;

public record PathEvaluation(
        double departureTime,
        double arrivalTime,
        ResourceVector resources,
        ObjectiveVector objectives
) {
    public double travelTime() {
        return arrivalTime - departureTime;
    }

    public Map<String, Object> asMap() {
        var map = new LinkedHashMap<String, Object>();
        map.put("departureTime", departureTime);
        map.put("arrivalTime", arrivalTime);
        map.put("travelTime", travelTime());
        map.put("resources", resources.asStringMap());
        map.put("objectives", objectives.asStringMap());
        return map;
    }
}
