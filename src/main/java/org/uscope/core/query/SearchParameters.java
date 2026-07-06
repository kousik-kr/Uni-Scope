package org.uscope.core.query;

import org.uscope.runtime.SimpleJson;

import java.util.Locale;
import java.util.Map;

public record SearchParameters(
        String engine,
        int recursionDepth,
        int budgetSplits,
        int maxAnchors,
        int threadCount,
        long seed,
        long deadlineMillis,
        double mergeTolerance,
        boolean cacheEnabled,
        ExecutionMode executionMode,
        int labelCap,
        double epsilonDominance,
        long timeLimitMillis,
        int topK
) {
    public static SearchParameters defaults() {
        return new SearchParameters("AUTO", 1, 8, 250, 1, 42L, 0L, 0.0, true,
                ExecutionMode.AUTO, 0, 0.0, 0L, 1);
    }

    public static SearchParameters from(Object raw) {
        var defaults = defaults();
        if (raw == null) {
            return defaults;
        }
        Map<String, Object> map = SimpleJson.asObject(raw, "searchParameters");
        String engine = SimpleJson.string(map, "engine", defaults.engine()).toUpperCase(Locale.ROOT);
        int depth = (int) SimpleJson.longValue(map, "recursionDepth", SimpleJson.longValue(map, "depth", defaults.recursionDepth()));
        int splits = (int) SimpleJson.longValue(map, "budgetSplits", defaults.budgetSplits());
        int anchors = (int) SimpleJson.longValue(map, "maxAnchors", defaults.maxAnchors());
        int threads = (int) SimpleJson.longValue(map, "threadCount", SimpleJson.longValue(map, "threads", defaults.threadCount()));
        long seed = SimpleJson.longValue(map, "seed", defaults.seed());
        long deadline = SimpleJson.longValue(map, "deadlineMillis", defaults.deadlineMillis());
        double tolerance = SimpleJson.doubleValue(map, "mergeTolerance", defaults.mergeTolerance());
        boolean cache = SimpleJson.booleanValue(map, "cacheEnabled", defaults.cacheEnabled());
        ExecutionMode mode = ExecutionMode.parse(SimpleJson.string(map, "executionMode", defaults.executionMode().name()));
        int labelCap = (int) SimpleJson.longValue(map, "labelCap", defaults.labelCap());
        double epsilon = SimpleJson.doubleValue(map, "epsilonDominance", defaults.epsilonDominance());
        long timeLimit = SimpleJson.longValue(map, "timeLimitMillis", SimpleJson.longValue(map, "timeLimit", defaults.timeLimitMillis()));
        int topK = (int) SimpleJson.longValue(map, "topK", defaults.topK());
        return new SearchParameters(engine, Math.max(0, depth), Math.max(1, splits), Math.max(0, anchors),
                Math.max(1, threads), seed, deadline, Math.max(0.0, tolerance), cache, mode,
                Math.max(0, labelCap), Math.max(0.0, epsilon), Math.max(0L, timeLimit), Math.max(1, topK));
    }

    public Map<String, Object> asMap() {
        var map = new java.util.LinkedHashMap<String, Object>();
        map.put("engine", engine);
        map.put("recursionDepth", recursionDepth);
        map.put("budgetSplits", budgetSplits);
        map.put("maxAnchors", maxAnchors);
        map.put("threadCount", threadCount);
        map.put("seed", seed);
        map.put("deadlineMillis", deadlineMillis);
        map.put("mergeTolerance", mergeTolerance);
        map.put("cacheEnabled", cacheEnabled);
        map.put("executionMode", executionMode.name());
        map.put("labelCap", labelCap);
        map.put("epsilonDominance", epsilonDominance);
        map.put("timeLimitMillis", timeLimitMillis);
        map.put("topK", topK);
        return map;
    }
}
