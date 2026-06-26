package org.uscope.core.query;

import org.uscope.runtime.SimpleJson;

import java.util.Locale;
import java.util.Map;

public record PreferenceModel(Type type) {
    public enum Type {
        WEIGHTED_SUM,
        LEXICOGRAPHIC,
        PARETO
    }

    public static PreferenceModel weightedSum() {
        return new PreferenceModel(Type.WEIGHTED_SUM);
    }

    public static PreferenceModel from(Object raw) {
        if (raw == null) {
            return weightedSum();
        }
        if (raw instanceof String s) {
            return new PreferenceModel(parseType(s));
        }
        Map<String, Object> map = SimpleJson.asObject(raw, "preference");
        return new PreferenceModel(parseType(SimpleJson.string(map, "type", "WEIGHTED_SUM")));
    }

    private static Type parseType(String raw) {
        String normalized = raw.trim().toUpperCase(Locale.ROOT).replace('-', '_');
        return switch (normalized) {
            case "WEIGHTED_SUM", "WEIGHTED", "BEST" -> Type.WEIGHTED_SUM;
            case "LEXICOGRAPHIC", "LEX" -> Type.LEXICOGRAPHIC;
            case "PARETO", "EPSILON_PARETO" -> Type.PARETO;
            default -> throw new IllegalArgumentException("Unknown preference model: " + raw);
        };
    }
}
