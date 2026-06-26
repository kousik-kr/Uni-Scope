package org.uscope.core.query;

import java.util.Locale;

public enum BudgetExpression {
    ABSOLUTE,
    FASTEST_PLUS_PERCENT,
    FASTEST_PLUS_ABSOLUTE,
    SHORTEST_MULTIPLIER;

    public static BudgetExpression parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return ABSOLUTE;
        }
        String normalized = raw.trim().toUpperCase(Locale.ROOT).replace('-', '_');
        return switch (normalized) {
            case "ABSOLUTE", "VALUE", "UPPER_BOUND" -> ABSOLUTE;
            case "FASTEST_PLUS_PERCENT", "FASTEST_PERCENT", "FASTEST_PLUS_PCT" -> FASTEST_PLUS_PERCENT;
            case "FASTEST_PLUS_ABSOLUTE", "FASTEST_PLUS_VALUE" -> FASTEST_PLUS_ABSOLUTE;
            case "SHORTEST_MULTIPLIER", "DISTANCE_MULTIPLIER" -> SHORTEST_MULTIPLIER;
            default -> throw new IllegalArgumentException("Unknown budget expression: " + raw);
        };
    }
}
