package org.uscope.core.function;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

public final class FunctionOps {
    private FunctionOps() {
    }

    public static TimeFunction restrict(TimeFunction function, double start, double end) {
        if (function instanceof ConstantFunction c) {
            return new ConstantFunction(c.value(), start, end);
        }
        var points = new ArrayList<SamplePoint>();
        points.add(new SamplePoint(start, function.valueAt(start)));
        for (var p : function.breakpoints()) {
            if (p.time() > start && p.time() < end) {
                points.add(p);
            }
        }
        points.add(new SamplePoint(end, function.valueAt(end)));
        return new PiecewiseLinearFunction(points);
    }

    public static List<SamplePoint> sample(TimeFunction function, List<Double> times) {
        var values = new ArrayList<SamplePoint>();
        for (double time : times) {
            values.add(new SamplePoint(time, function.valueAt(time)));
        }
        return values;
    }

    public static TimeFunction add(TimeFunction left, TimeFunction right) {
        if (left instanceof ConstantFunction lc && right instanceof ConstantFunction rc) {
            return new ConstantFunction(lc.value() + rc.value(),
                    Math.max(left.domainStart(), right.domainStart()),
                    Math.min(left.domainEnd(), right.domainEnd()));
        }
        var times = new TreeSet<Double>();
        for (var p : left.breakpoints()) {
            times.add(p.time());
        }
        for (var p : right.breakpoints()) {
            times.add(p.time());
        }
        var points = new ArrayList<SamplePoint>();
        for (double time : times) {
            points.add(new SamplePoint(time, left.valueAt(time) + right.valueAt(time)));
        }
        return new PiecewiseLinearFunction(points);
    }

    public static FunctionBounds bounds(TimeFunction function, double start, double end) {
        if (function instanceof ConstantFunction c) {
            return new FunctionBounds(c.value(), c.value());
        }
        double min = Math.min(function.valueAt(start), function.valueAt(end));
        double max = Math.max(function.valueAt(start), function.valueAt(end));
        for (var p : function.breakpoints()) {
            if (p.time() >= Math.min(start, end) && p.time() <= Math.max(start, end)) {
                min = Math.min(min, p.value());
                max = Math.max(max, p.value());
            }
        }
        return new FunctionBounds(min, max);
    }

    public static double arrivalTime(TimeFunction travelTimeFunction, double departureTime) {
        return departureTime + travelTimeFunction.valueAt(departureTime);
    }

    public static TimeFunction composeArrival(TimeFunction travelTimeFunction) {
        var points = new ArrayList<SamplePoint>();
        for (var p : travelTimeFunction.breakpoints()) {
            points.add(new SamplePoint(p.time(), p.time() + p.value()));
        }
        if (points.size() == 1) {
            var p = points.getFirst();
            points.add(new SamplePoint(p.time() + 1.0, p.value() + 1.0));
        }
        return new PiecewiseLinearFunction(points);
    }

    public static double latestDeparture(TimeFunction travelTimeFunction, double latestArrival) {
        if (travelTimeFunction instanceof ConstantFunction c) {
            return latestArrival - c.value();
        }
        double low = travelTimeFunction.domainStart();
        double high = Math.min(latestArrival, travelTimeFunction.domainEnd());
        if (high < low) {
            high = latestArrival;
            low = Math.min(travelTimeFunction.domainStart(), high - Math.max(1.0, travelTimeFunction.maxValue(travelTimeFunction.domainStart(), travelTimeFunction.domainEnd())));
        }
        for (int i = 0; i < 80; i++) {
            double mid = (low + high) / 2.0;
            if (mid + travelTimeFunction.valueAt(mid) <= latestArrival) {
                low = mid;
            } else {
                high = mid;
            }
        }
        return low;
    }

    public static CompressedFunction compress(TimeFunction function, double tolerance) {
        if (function instanceof PiecewiseLinearFunction pwl) {
            return pwl.compress(tolerance);
        }
        return new CompressedFunction(function, new ApproximationMetadata(
                function.breakpoints().size(), function.breakpoints().size(), tolerance, 0.0));
    }
}
