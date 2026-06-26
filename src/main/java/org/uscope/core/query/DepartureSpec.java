package org.uscope.core.query;

import org.uscope.runtime.SimpleJson;

import java.util.Locale;
import java.util.Map;

public record DepartureSpec(Type type, double start, double end) {
    public enum Type {
        STATIC,
        POINT,
        INTERVAL
    }

    public DepartureSpec {
        if (Double.isNaN(start) || Double.isNaN(end) || end < start) {
            throw new IllegalArgumentException("Invalid departure interval.");
        }
        if (type == null) {
            type = start == end ? Type.POINT : Type.INTERVAL;
        }
    }

    public static DepartureSpec point(double time) {
        return new DepartureSpec(Type.POINT, time, time);
    }

    public static DepartureSpec interval(double start, double end) {
        return new DepartureSpec(Type.INTERVAL, start, end);
    }

    public boolean isPoint() {
        return start == end;
    }

    public static DepartureSpec from(Object raw) {
        if (raw == null) {
            return point(0.0);
        }
        if (raw instanceof Number n) {
            return point(n.doubleValue());
        }
        if (raw instanceof String s) {
            return point(Double.parseDouble(s));
        }
        Map<String, Object> map = SimpleJson.asObject(raw, "departure");
        String typeRaw = SimpleJson.string(map, "type", "POINT");
        Type type = Type.valueOf(typeRaw.trim().toUpperCase(Locale.ROOT));
        double start;
        double end;
        if (type == Type.INTERVAL) {
            start = SimpleJson.doubleValue(map, "start", SimpleJson.doubleValue(map, "startTime", 0.0));
            end = SimpleJson.doubleValue(map, "end", SimpleJson.doubleValue(map, "endTime", start));
        } else {
            start = SimpleJson.doubleValue(map, "time", SimpleJson.doubleValue(map, "start", 0.0));
            end = start;
        }
        return new DepartureSpec(type, start, end);
    }
}
