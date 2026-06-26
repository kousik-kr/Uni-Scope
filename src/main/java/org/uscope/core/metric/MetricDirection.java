package org.uscope.core.metric;

import java.util.Locale;

public enum MetricDirection {
    MIN,
    MAX;

    public static MetricDirection parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return MAX;
        }
        String normalized = raw.trim().toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "MIN", "MINIMIZE", "MINIMISE", "LOWER_IS_BETTER" -> MIN;
            case "MAX", "MAXIMIZE", "MAXIMISE", "HIGHER_IS_BETTER" -> MAX;
            default -> throw new IllegalArgumentException("Unknown metric direction: " + raw);
        };
    }
}
