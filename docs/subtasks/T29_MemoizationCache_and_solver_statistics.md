# Codex Subtask T29: MemoizationCache and solver statistics

Group: Runtime  
Suggested dependencies: T20, T21, T24

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement `MemoizationCache` for repeated shortest-path, F-labeling, B-labeling, feasible-region, and subproblem results. Implement `SolverStats` with counters for nodes expanded, anchors evaluated, candidates generated/accepted, constraint rejections, breakpoints processed, tasks, and cache hits/misses. Wire stats into existing engines without changing behavior.

## Files/packages to create or modify

- `src/main/java/org/uscope/runtime/MemoizationCache.java`
- `src/main/java/org/uscope/runtime/SolverStats.java`
- `src/test/java/org/uscope/runtime/MemoizationCacheTest.java`

## Acceptance criteria

- Repeated identical oracle calls produce cache hits.
- Stats appear in SolverResult JSON.
- Cache keys include graph/query/subproblem/departure/budget/depth.
- Cache can be disabled by config for reproducibility.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
