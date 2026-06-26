package org.uscope.core.metric;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public final class MetricId implements Comparable<MetricId> {
    private static final Pattern VALID = Pattern.compile("[a-z][a-z0-9_\\-]*");

    public static final MetricId TRAVEL_TIME = of("travel_time");
    public static final MetricId DISTANCE = of("distance");
    public static final MetricId SCORE = of("score");
    public static final MetricId SAFETY = of("safety");
    public static final MetricId SCENIC = of("scenic");
    public static final MetricId NAVIGABILITY = of("navigability");
    public static final MetricId RISK = of("risk");
    public static final MetricId TOLL = of("toll");
    public static final MetricId ENERGY = of("energy");

    private final String value;

    private MetricId(String value) {
        this.value = value;
    }

    public static MetricId of(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Metric id must not be blank.");
        }
        String normalized = raw.trim()
                .replace(' ', '_')
                .replace('-', '_')
                .toLowerCase(Locale.ROOT);
        if (normalized.equals("time") || normalized.equals("base_travel_time") || normalized.equals("travel")) {
            normalized = "travel_time";
        }
        if (!VALID.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Invalid metric id: " + raw);
        }
        return new MetricId(normalized);
    }

    public String value() {
        return value;
    }

    public boolean isTravelTime() {
        return equals(TRAVEL_TIME);
    }

    @Override
    public int compareTo(MetricId other) {
        return value.compareTo(other.value);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof MetricId that && value.equals(that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
