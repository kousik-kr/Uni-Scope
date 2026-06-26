package org.uscope.core.function;

import java.util.List;

public final class ConstantFunction implements TimeFunction {
    private final double value;
    private final double domainStart;
    private final double domainEnd;

    public ConstantFunction(double value) {
        this(value, 0.0, 1440.0);
    }

    public ConstantFunction(double value, double domainStart, double domainEnd) {
        if (Double.isNaN(value) || Double.isNaN(domainStart) || Double.isNaN(domainEnd) || domainEnd < domainStart) {
            throw new IllegalArgumentException("Invalid constant function.");
        }
        this.value = value;
        this.domainStart = domainStart;
        this.domainEnd = domainEnd;
    }

    public double value() {
        return value;
    }

    @Override
    public String type() {
        return "constant";
    }

    @Override
    public double domainStart() {
        return domainStart;
    }

    @Override
    public double domainEnd() {
        return domainEnd;
    }

    @Override
    public double valueAt(double time) {
        return value;
    }

    @Override
    public List<SamplePoint> breakpoints() {
        if (domainStart == domainEnd) {
            return List.of(new SamplePoint(domainStart, value));
        }
        return List.of(new SamplePoint(domainStart, value), new SamplePoint(domainEnd, value));
    }

    @Override
    public double minValue(double start, double end) {
        return value;
    }

    @Override
    public double maxValue(double start, double end) {
        return value;
    }

    @Override
    public String toString() {
        return "ConstantFunction[" + value + "]";
    }
}
