package org.uscope.core.function;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class PiecewiseLinearFunction implements TimeFunction {
    private final List<SamplePoint> points;

    public PiecewiseLinearFunction(List<SamplePoint> points) {
        if (points == null || points.isEmpty()) {
            throw new IllegalArgumentException("Piecewise-linear function requires at least one point.");
        }
        var copy = new ArrayList<>(points);
        copy.sort(Comparator.comparingDouble(SamplePoint::time));
        for (int i = 0; i < copy.size(); i++) {
            var p = copy.get(i);
            if (Double.isNaN(p.time()) || Double.isNaN(p.value())) {
                throw new IllegalArgumentException("Piecewise-linear function contains NaN.");
            }
            if (i > 0 && copy.get(i - 1).time() == p.time()) {
                throw new IllegalArgumentException("Duplicate breakpoint time: " + p.time());
            }
        }
        this.points = Collections.unmodifiableList(copy);
    }

    public static PiecewiseLinearFunction of(double... timeValuePairs) {
        if (timeValuePairs.length % 2 != 0) {
            throw new IllegalArgumentException("Expected time,value pairs.");
        }
        var points = new ArrayList<SamplePoint>();
        for (int i = 0; i < timeValuePairs.length; i += 2) {
            points.add(new SamplePoint(timeValuePairs[i], timeValuePairs[i + 1]));
        }
        return new PiecewiseLinearFunction(points);
    }

    @Override
    public String type() {
        return "piecewise_linear";
    }

    @Override
    public double domainStart() {
        return points.getFirst().time();
    }

    @Override
    public double domainEnd() {
        return points.getLast().time();
    }

    @Override
    public double valueAt(double time) {
        if (time <= points.getFirst().time()) {
            return points.getFirst().value();
        }
        if (time >= points.getLast().time()) {
            return points.getLast().value();
        }
        int lo = 0;
        int hi = points.size() - 1;
        while (lo + 1 < hi) {
            int mid = (lo + hi) >>> 1;
            if (points.get(mid).time() <= time) {
                lo = mid;
            } else {
                hi = mid;
            }
        }
        var a = points.get(lo);
        var b = points.get(lo + 1);
        double alpha = (time - a.time()) / (b.time() - a.time());
        return a.value() + alpha * (b.value() - a.value());
    }

    @Override
    public List<SamplePoint> breakpoints() {
        return points;
    }

    @Override
    public double minValue(double start, double end) {
        return bounds(start, end).min();
    }

    @Override
    public double maxValue(double start, double end) {
        return bounds(start, end).max();
    }

    private FunctionBounds bounds(double start, double end) {
        if (end < start) {
            double temp = start;
            start = end;
            end = temp;
        }
        double min = Math.min(valueAt(start), valueAt(end));
        double max = Math.max(valueAt(start), valueAt(end));
        for (var p : points) {
            if (p.time() >= start && p.time() <= end) {
                min = Math.min(min, p.value());
                max = Math.max(max, p.value());
            }
        }
        return new FunctionBounds(min, max);
    }

    public CompressedFunction compress(double tolerance) {
        if (points.size() <= 2 || tolerance <= 0.0) {
            return new CompressedFunction(this, new ApproximationMetadata(points.size(), points.size(), tolerance, 0.0));
        }
        var keep = new ArrayList<SamplePoint>();
        keep.add(points.getFirst());
        double maxError = 0.0;
        for (int i = 1; i < points.size() - 1; i++) {
            var prev = keep.getLast();
            var current = points.get(i);
            var next = points.get(i + 1);
            double expected = interpolate(prev, next, current.time());
            double error = Math.abs(expected - current.value());
            maxError = Math.max(maxError, error);
            if (error > tolerance) {
                keep.add(current);
            }
        }
        keep.add(points.getLast());
        return new CompressedFunction(
                new PiecewiseLinearFunction(keep),
                new ApproximationMetadata(points.size(), keep.size(), tolerance, maxError));
    }

    private static double interpolate(SamplePoint a, SamplePoint b, double time) {
        if (a.time() == b.time()) {
            return a.value();
        }
        double alpha = (time - a.time()) / (b.time() - a.time());
        return a.value() + alpha * (b.value() - a.value());
    }

    @Override
    public String toString() {
        return "PiecewiseLinearFunction" + points;
    }
}
