package org.uscope.core.function;

import java.util.List;

public interface TimeFunction {
    String type();

    double domainStart();

    double domainEnd();

    double valueAt(double time);

    List<SamplePoint> breakpoints();

    default double minValue(double start, double end) {
        return FunctionOps.bounds(this, start, end).min();
    }

    default double maxValue(double start, double end) {
        return FunctionOps.bounds(this, start, end).max();
    }

    default boolean isConstant() {
        return this instanceof ConstantFunction;
    }
}
