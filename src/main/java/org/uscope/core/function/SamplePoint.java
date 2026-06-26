package org.uscope.core.function;

public record SamplePoint(double time, double value) {
    public SamplePoint {
        if (Double.isNaN(time) || Double.isNaN(value)) {
            throw new IllegalArgumentException("Sample point cannot contain NaN.");
        }
    }
}
