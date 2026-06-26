package org.uscope.core.result;

import org.uscope.core.path.Path;
import org.uscope.core.path.PathEvaluation;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record RouteResult(
        int rank,
        Path path,
        PathEvaluation evaluation,
        double utility,
        Map<String, Double> normalizedBenefits,
        List<ConstraintSlack> constraints,
        String engine
) {
    public Map<String, Object> asMap() {
        var map = new LinkedHashMap<String, Object>();
        map.put("rank", rank);
        map.put("engine", engine);
        map.put("path", path.asMap());
        map.putAll(evaluation.asMap());
        map.put("utility", utility);
        map.put("normalizedBenefits", normalizedBenefits);
        map.put("constraints", constraints.stream().map(ConstraintSlack::asMap).toList());
        return map;
    }
}
