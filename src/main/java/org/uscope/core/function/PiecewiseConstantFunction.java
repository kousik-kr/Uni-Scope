package org.uscope.core.function;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class PiecewiseConstantFunction implements TimeFunction {
    private final List<ConstantInterval> intervals;

    public PiecewiseConstantFunction(List<ConstantInterval> intervals) {
        if (intervals == null || intervals.isEmpty()) {
            throw new IllegalArgumentException("Piecewise-constant function requires at least one interval.");
        }
        var copy = new ArrayList<>(intervals);
        copy.sort(Comparator.comparingDouble(ConstantInterval::start));
        for (int i = 0; i < copy.size(); i++) {
            var interval = copy.get(i);
            if (i > 0 && copy.get(i - 1).end() > interval.start()) {
                throw new IllegalArgumentException("Piecewise-constant intervals overlap.");
            }
        }
        this.intervals = Collections.unmodifiableList(copy);
    }

    public static PiecewiseConstantFunction of(double... startEndValueTriples) {
        if (startEndValueTriples.length % 3 != 0) {
            throw new IllegalArgumentException("Expected start,end,value triples.");
        }
        var intervals = new ArrayList<ConstantInterval>();
        for (int i = 0; i < startEndValueTriples.length; i += 3) {
            intervals.add(new ConstantInterval(startEndValueTriples[i], startEndValueTriples[i + 1], startEndValueTriples[i + 2]));
        }
        return new PiecewiseConstantFunction(intervals);
    }

    public List<ConstantInterval> intervals() {
        return intervals;
    }

    @Override
    public String type() {
        return "piecewise_constant";
    }

    @Override
    public double domainStart() {
        return intervals.getFirst().start();
    }

    @Override
    public double domainEnd() {
        return intervals.getLast().end();
    }

    @Override
    public double valueAt(double time) {
        if (time <= intervals.getFirst().start()) {
            return intervals.getFirst().value();
        }
        if (time >= intervals.getLast().end()) {
            return intervals.getLast().value();
        }
        int lo = 0;
        int hi = intervals.size() - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            var interval = intervals.get(mid);
            if (time < interval.start()) {
                hi = mid - 1;
            } else if (time >= interval.end()) {
                lo = mid + 1;
            } else {
                return interval.value();
            }
        }
        return intervals.get(Math.max(0, Math.min(intervals.size() - 1, lo))).value();
    }

    @Override
    public List<SamplePoint> breakpoints() {
        var points = new ArrayList<SamplePoint>();
        for (var interval : intervals) {
            points.add(new SamplePoint(interval.start(), interval.value()));
        }
        points.add(new SamplePoint(intervals.getLast().end(), intervals.getLast().value()));
        return Collections.unmodifiableList(points);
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
        double min = Double.POSITIVE_INFINITY;
        double max = Double.NEGATIVE_INFINITY;
        for (var interval : intervals) {
            if (interval.overlaps(start, end) || (start == end && start >= interval.start() && start <= interval.end())) {
                min = Math.min(min, interval.value());
                max = Math.max(max, interval.value());
            }
        }
        if (Double.isInfinite(min)) {
            double value = valueAt(start);
            return new FunctionBounds(value, value);
        }
        return new FunctionBounds(min, max);
    }

    @Override
    public String toString() {
        return "PiecewiseConstantFunction" + intervals;
    }
}
