# Codex Subtask T36: IntervalBidirectionalEngine orchestration

Group: Interval engine  
Suggested dependencies: T24, T32, T33, T34, T35

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement `IntervalBidirectionalEngine`. It must initialize SharedFrontierState, launch forward and backward frontier searches, wait until both finish or deadline expires, then process intersection nodes through LabelPairMerger and add candidates to the archive. Support point interval start=end as a degenerate case where practical.

## Files/packages to create or modify

- `src/main/java/org/uscope/engine/IntervalBidirectionalEngine.java`
- `src/test/java/org/uscope/engine/IntervalBidirectionalEngineTest.java`

## Acceptance criteria

- Engine returns a valid candidate on a toy interval TD graph.
- Finds intersections and merges label pairs.
- Returns best-so-far under deadline.
- Supports BEST and TOP_K output modes.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
