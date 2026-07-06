package org.uscope.core.query;

import java.util.Locale;

public enum ExecutionMode {
    AUTO,
    EXACT_SAFE,
    ADAPTIVE_ANYTIME;

    public static ExecutionMode parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return AUTO;
        }
        String normalized = raw.trim().toUpperCase(Locale.ROOT).replace('-', '_');
        return switch (normalized) {
            case "AUTO" -> AUTO;
            case "EXACT", "EXACT_SAFE", "SAFE", "EXACTSAFE" -> EXACT_SAFE;
            case "ADAPTIVE", "ANYTIME", "ADAPTIVE_ANYTIME" -> ADAPTIVE_ANYTIME;
            default -> throw new IllegalArgumentException("Unknown execution mode: " + raw);
        };
    }
}