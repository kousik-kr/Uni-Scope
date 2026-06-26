package org.uscope.runtime;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.Future;

public final class DeterministicExecutor implements AutoCloseable {
    private final int threadCount;
    private final ForkJoinPool pool;
    private final SolverStats stats;

    public DeterministicExecutor(int threadCount, SolverStats stats) {
        this.threadCount = Math.max(1, threadCount);
        this.stats = stats;
        this.pool = this.threadCount == 1 ? null : new ForkJoinPool(this.threadCount);
    }

    public void invokeAll(List<Runnable> tasks) {
        stats.add("tasksCreated", tasks.size());
        if (threadCount == 1) {
            for (var task : tasks) {
                task.run();
                stats.increment("tasksCompleted");
            }
            return;
        }
        var futures = new ArrayList<Future<?>>();
        for (var task : tasks) {
            futures.add(pool.submit(() -> {
                task.run();
                stats.increment("tasksCompleted");
            }));
        }
        for (var future : futures) {
            try {
                future.get();
            } catch (Exception ex) {
                throw new IllegalStateException("Parallel task failed.", ex);
            }
        }
        stats.put("parallelism", threadCount);
        stats.put("steals", pool.getStealCount());
    }

    @Override
    public void close() {
        if (pool != null) {
            pool.shutdown();
        }
    }
}
