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
        boolean cacheEnabled
) {
    public static SearchParameters defaults() {
        return new SearchParameters("AUTO", 1, 8, 250, 1, 42L, 0L, 0.0, true);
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
        return new SearchParameters(engine, Math.max(0, depth), Math.max(1, splits), Math.max(0, anchors),
                Math.max(1, threads), seed, deadline, Math.max(0.0, tolerance), cache);
    }

    public Map<String, Object> asMap() {
        return Map.of(
                "engine", engine,
                "recursionDepth", recursionDepth,
                "budgetSplits", budgetSplits,
                "maxAnchors", maxAnchors,
                "threadCount", threadCount,
                "seed", seed,
                "deadlineMillis", deadlineMillis,
                "mergeTolerance", mergeTolerance,
                "cacheEnabled", cacheEnabled
        );
    }
}
