package org.uscope.core.query;

import org.uscope.runtime.SimpleJson;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public record QueryPolicy(PolicyType type, ExecutionMode executionMode, int labelCap, double epsilonDominance, long timeLimitMillis, int topK) {
    public enum PolicyType {
        WEIGHTED,
        LEXICOGRAPHIC,
        TOP_K,
        PARETO;

        public static PolicyType parse(String raw) {
            if (raw == null || raw.isBlank()) {
                return WEIGHTED;
            }
            String normalized = raw.trim().toUpperCase(Locale.ROOT).replace('-', '_');
            return switch (normalized) {
                case "WEIGHTED", "WEIGHTED_SUM", "UTILITY" -> WEIGHTED;
                case "LEX", "LEXICOGRAPHIC" -> LEXICOGRAPHIC;
                case "TOP_K", "TOPK" -> TOP_K;
                case "PARETO", "EPSILON_PARETO" -> PARETO;
                default -> throw new IllegalArgumentException("Unknown query policy: " + raw);
            };
        }
    }

    public QueryPolicy {
        if (type == null) {
            type = PolicyType.WEIGHTED;
        }
        if (executionMode == null) {
            executionMode = ExecutionMode.AUTO;
        }
        if (labelCap < 0) {
            labelCap = 0;
        }
        if (epsilonDominance < 0.0) {
            epsilonDominance = 0.0;
        }
        if (timeLimitMillis < 0L) {
            timeLimitMillis = 0L;
        }
        if (topK < 1) {
            topK = 1;
        }
    }

    public static QueryPolicy defaults() {
        return new QueryPolicy(PolicyType.WEIGHTED, ExecutionMode.AUTO, 0, 0.0, 0L, 1);
    }

    public static QueryPolicy from(Object raw, PreferenceModel preference, OutputMode outputMode, SearchParameters searchParameters) {
        QueryPolicy defaults = defaultsFrom(preference, outputMode, searchParameters);
        if (raw == null) {
            return defaults;
        }
        if (raw instanceof String s) {
            return new QueryPolicy(PolicyType.parse(s), defaults.executionMode(), defaults.labelCap(), defaults.epsilonDominance(), defaults.timeLimitMillis(), defaults.topK());
        }
        Map<String, Object> map = SimpleJson.asObject(raw, "policy");
        PolicyType type = PolicyType.parse(SimpleJson.string(map, "type", defaults.type().name()));
        ExecutionMode mode = ExecutionMode.parse(SimpleJson.string(map, "executionMode", SimpleJson.string(map, "mode", defaults.executionMode().name())));
        int labelCap = (int) SimpleJson.longValue(map, "labelCap", defaults.labelCap());
        double epsilon = SimpleJson.doubleValue(map, "epsilonDominance", SimpleJson.doubleValue(map, "epsilon", defaults.epsilonDominance()));
        long timeLimit = SimpleJson.longValue(map, "timeLimitMillis", SimpleJson.longValue(map, "timeLimit", defaults.timeLimitMillis()));
        int topK = (int) SimpleJson.longValue(map, "topK", defaults.topK());
        return new QueryPolicy(type, mode, labelCap, epsilon, timeLimit, topK);
    }

    private static QueryPolicy defaultsFrom(PreferenceModel preference, OutputMode outputMode, SearchParameters searchParameters) {
        PolicyType type = preference == null ? PolicyType.WEIGHTED : switch (preference.type()) {
            case WEIGHTED_SUM -> PolicyType.WEIGHTED;
            case LEXICOGRAPHIC -> PolicyType.LEXICOGRAPHIC;
            case PARETO -> PolicyType.PARETO;
        };
        if (outputMode != null) {
            if (outputMode.type() == OutputMode.Type.TOP_K) {
                type = PolicyType.TOP_K;
            } else if (outputMode.type() == OutputMode.Type.EPSILON_PARETO) {
                type = PolicyType.PARETO;
            }
        }
        return new QueryPolicy(type,
                searchParameters == null ? ExecutionMode.AUTO : searchParameters.executionMode(),
                searchParameters == null ? 0 : searchParameters.labelCap(),
                searchParameters == null ? 0.0 : searchParameters.epsilonDominance(),
                searchParameters == null ? 0L : searchParameters.timeLimitMillis(),
                outputMode == null ? 1 : Math.max(1, outputMode.k()));
    }

    public Map<String, Object> asMap() {
        var map = new LinkedHashMap<String, Object>();
        map.put("type", type.name());
        map.put("executionMode", executionMode.name());
        map.put("labelCap", labelCap);
        map.put("epsilonDominance", epsilonDominance);
        map.put("timeLimitMillis", timeLimitMillis);
        map.put("topK", topK);
        return map;
    }
}