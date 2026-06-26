package org.uscope.runtime;

public final class Deadline {
    private final long deadlineNanos;

    private Deadline(long deadlineNanos) {
        this.deadlineNanos = deadlineNanos;
    }

    public static Deadline none() {
        return new Deadline(Long.MAX_VALUE);
    }

    public static Deadline fromNowMillis(long millis) {
        if (millis <= 0) {
            return none();
        }
        long now = System.nanoTime();
        long nanos = millis * 1_000_000L;
        long deadline = Long.MAX_VALUE - now < nanos ? Long.MAX_VALUE : now + nanos;
        return new Deadline(deadline);
    }

    public boolean expired() {
        return System.nanoTime() >= deadlineNanos;
    }

    public long remainingMillis() {
        if (deadlineNanos == Long.MAX_VALUE) {
            return Long.MAX_VALUE;
        }
        long remaining = deadlineNanos - System.nanoTime();
        return Math.max(0L, remaining / 1_000_000L);
    }
}
