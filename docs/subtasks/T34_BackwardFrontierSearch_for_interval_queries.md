# Codex Subtask T34: BackwardFrontierSearch for interval queries

Group: Interval engine  
Suggested dependencies: T10, T11, T12, T19, T32

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement `BackwardFrontierSearch`. Starting at destination over the feasible arrival interval, expand incoming edges in reverse, construct backward path functions toward destination, prevent loops via successor history, apply split/merge optimizations, and store labels in SharedFrontierState. Use lower-bound source-to-node pruning and one extra incoming-edge expansion after the half-budget boundary.

## Files/packages to create or modify

- `src/main/java/org/uscope/engine/interval/BackwardFrontierSearch.java`
- `src/test/java/org/uscope/engine/interval/BackwardFrontierSearchTest.java`

## Acceptance criteria

- Backward labels are stored by reached node on toy interval graph.
- Backward function composition aligns with edge traversal semantics.
- Intersection detection works with forward labels already present.
- Termination and extra-edge behavior are tested.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
