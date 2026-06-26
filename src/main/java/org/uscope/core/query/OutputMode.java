package org.uscope.core.query;

import org.uscope.runtime.SimpleJson;

import java.util.Locale;
import java.util.Map;

public record OutputMode(Type type, int k, double epsilon) {
    public enum Type {
        BEST,
        TOP_K,
        EPSILON_PARETO
    }

    public OutputMode {
        if (k < 1) {
            k = 1;
        }
        if (epsilon < 0.0) {
            epsilon = 0.0;
        }
    }

    public static OutputMode best() {
        return new OutputMode(Type.BEST, 1, 0.0);
    }

    public static OutputMode from(Object raw) {
        if (raw == null) {
            return best();
        }
        if (raw instanceof String s) {
            return new OutputMode(parseType(s), 1, 0.0);
        }
        Map<String, Object> map = SimpleJson.asObject(raw, "outputMode");
        Type type = parseType(SimpleJson.string(map, "type", "BEST"));
        int k = (int) SimpleJson.longValue(map, "k", SimpleJson.longValue(map, "topK", 1));
        double epsilon = SimpleJson.doubleValue(map, "epsilon", 0.0);
        return new OutputMode(type, k, epsilon);
    }

    private static Type parseType(String raw) {
        String normalized = raw.trim().toUpperCase(Locale.ROOT).replace('-', '_');
        return switch (normalized) {
            case "BEST", "SINGLE" -> Type.BEST;
            case "TOP_K", "TOPK" -> Type.TOP_K;
            case "EPSILON_PARETO", "PARETO" -> Type.EPSILON_PARETO;
            default -> throw new IllegalArgumentException("Unknown output mode: " + raw);
        };
    }
}
