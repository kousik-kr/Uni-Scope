package org.uscope.runtime;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class MemoizationCache {
    private final boolean enabled;
    private final ConcurrentHashMap<String, Object> values = new ConcurrentHashMap<>();
    private final SolverStats stats;

    public MemoizationCache(boolean enabled, SolverStats stats) {
        this.enabled = enabled;
        this.stats = stats;
    }

    public boolean enabled() {
        return enabled;
    }

    @SuppressWarnings("unchecked")
    public <T> Optional<T> get(String key, Class<T> type) {
        if (!enabled) {
            return Optional.empty();
        }
        Object value = values.get(key);
        if (value == null) {
            stats.increment("cacheMisses");
            return Optional.empty();
        }
        stats.increment("cacheHits");
        return Optional.of((T) value);
    }

    public void put(String key, Object value) {
        if (enabled) {
            values.put(key, value);
        }
    }

    public int size() {
        return values.size();
    }
}
