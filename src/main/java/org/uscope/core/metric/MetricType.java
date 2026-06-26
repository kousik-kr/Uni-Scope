package org.uscope.core.metric;

import java.util.Locale;

public enum MetricType {
    RESOURCE,
    OBJECTIVE;

    public static MetricType parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return RESOURCE;
        }
        String normalized = raw.trim().toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "RESOURCE", "CONSTRAINT" -> RESOURCE;
            case "OBJECTIVE", "REWARD", "UTILITY" -> OBJECTIVE;
            default -> throw new IllegalArgumentException("Unknown metric type: " + raw);
        };
    }
}
