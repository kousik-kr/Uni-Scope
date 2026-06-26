package org.uscope.core.function;

public record ConstantInterval(double start, double end, double value) {
    public ConstantInterval {
        if (Double.isNaN(start) || Double.isNaN(end) || Double.isNaN(value) || end < start) {
            throw new IllegalArgumentException("Invalid constant interval: [" + start + ", " + end + "]");
        }
    }

    public boolean overlaps(double domainStart, double domainEnd) {
        return start < domainEnd && end > domainStart;
    }
}
