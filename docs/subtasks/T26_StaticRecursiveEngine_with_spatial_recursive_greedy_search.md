# Codex Subtask T26: StaticRecursiveEngine with spatial recursive greedy search

Group: Engine static  
Suggested dependencies: T13, T18, T19, T23, T24

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement `StaticRecursiveEngine` as the static recursive greedy engine inspired by Spatial-RG. Start from the shortest path between u and v. For positive-score anchor edges inside an ellipse or lower-bound feasible region, recursively compute left and right subpaths for feasible budget splits. Compose P_left + edge + P_right, enforce looplessness, validate constraints, and add candidates to the archive.

## Files/packages to create or modify

- `src/main/java/org/uscope/engine/StaticRecursiveEngine.java`
- `src/main/java/org/uscope/engine/anchor/*.java`
- `src/test/java/org/uscope/engine/StaticRecursiveEngineTest.java`

## Acceptance criteria

- Depth 1 improves or matches the shortest path on a toy graph with a high-score detour.
- Loopless composition rejects repeated vertices.
- Budget split enumeration is configurable.
- Deadline returns best-so-far.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
