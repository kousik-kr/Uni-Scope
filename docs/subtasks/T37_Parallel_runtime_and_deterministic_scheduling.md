# Codex Subtask T37: Parallel runtime and deterministic scheduling

Group: Runtime/parallel  
Suggested dependencies: T26, T28, T36

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement configurable parallel execution using Java ForkJoinPool or a simple WorkStealingExecutor. Parallelize independent anchor evaluation, pivot evaluation, interval forward/backward searches, and intersection-node merging. Provide deterministic tie-breaking and reproducibility when thread count, seed, and query are fixed.

## Files/packages to create or modify

- `src/main/java/org/uscope/runtime/WorkStealingExecutor.java`
- `src/main/java/org/uscope/runtime/JobPool.java`
- `src/main/java/org/uscope/engine/**/*.java`
- `src/test/java/org/uscope/runtime/ParallelRuntimeTest.java`

## Acceptance criteria

- Thread count is configurable.
- Single-thread and multi-thread runs return the same best result on deterministic toy tests.
- Stats report tasks created, completed, steals, and max queue size.
- Parallel mode improves runtime or best-so-far on a medium synthetic graph.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
