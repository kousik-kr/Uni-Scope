# Codex Subtask T20: Time-dependent F-labeling oracle

Group: Oracles  
Suggested dependencies: T03, T07, T13, T19

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement `TimeDependentFLabeling`. For a source, point departure time, primary budget, and graph, compute earliest-arrival labels using FIFO time-dependent relaxation. Terminate when the queue top exceeds departure+budget or the queue is empty. Store closed node set, earliest arrival values, and predecessor paths for reconstruction.

## Files/packages to create or modify

- `src/main/java/org/uscope/oracle/TimeDependentFLabeling.java`
- `src/main/java/org/uscope/oracle/Label.java`
- `src/test/java/org/uscope/oracle/TimeDependentFLabelingTest.java`

## Acceptance criteria

- Works on static toy graph as a degenerate TD graph.
- Respects piecewise travel-time functions and FIFO relaxation.
- Budget-limited closure excludes nodes beyond deadline.
- Predecessor path reconstructs the earliest-arrival path.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
