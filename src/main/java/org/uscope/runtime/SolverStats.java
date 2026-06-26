package org.uscope.runtime;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public final class SolverStats {
    private final ConcurrentHashMap<String, AtomicLong> counters = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Object> values = new ConcurrentHashMap<>();

    public void increment(String name) {
        add(name, 1L);
    }

    public void add(String name, long delta) {
        counters.computeIfAbsent(name, ignored -> new AtomicLong()).addAndGet(delta);
    }

    public long get(String name) {
        AtomicLong counter = counters.get(name);
        return counter == null ? 0L : counter.get();
    }

    public void put(String name, Object value) {
        values.put(name, value);
    }

    public void observeMemory() {
        Runtime runtime = Runtime.getRuntime();
        put("usedMemoryBytes", runtime.totalMemory() - runtime.freeMemory());
        put("maxMemoryBytes", runtime.maxMemory());
    }

    public Map<String, Object> asMap() {
        var map = new LinkedHashMap<String, Object>();
        counters.keySet().stream().sorted().forEach(key -> map.put(key, counters.get(key).get()));
        values.keySet().stream().sorted().forEach(key -> map.put(key, values.get(key)));
        return map;
    }

    public void merge(SolverStats other) {
        other.counters.forEach((key, value) -> add(key, value.get()));
        other.values.forEach(this::put);
    }
}
