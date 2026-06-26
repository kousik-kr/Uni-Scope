# Codex Subtask T28: Recursive Point TD engine with pivot enumeration

Group: Engine point TD  
Suggested dependencies: T27, T29

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Extend `PointTDEdgePivotEngine` to support recursion depth greater than 1. Implement `PivotEnumerator` to enumerate feasible temporal/budget pivots for an anchor edge. Recursively solve the left subproblem and right subproblem, align right departure with the arrival over the anchor edge, compose paths, validate looplessness and constraints, and update the archive.

## Files/packages to create or modify

- `src/main/java/org/uscope/engine/point/PivotEnumerator.java`
- `src/main/java/org/uscope/engine/PointTDEdgePivotEngine.java`
- `src/test/java/org/uscope/engine/PointTDEdgePivotEngineRecursiveTest.java`

## Acceptance criteria

- Depth 2 returns utility greater than or equal to depth 1 on constructed toy graph.
- Recursive calls respect updated departure and remaining budget.
- No repeated vertices in returned path.
- Deadline expiration returns the best candidate found so far.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
