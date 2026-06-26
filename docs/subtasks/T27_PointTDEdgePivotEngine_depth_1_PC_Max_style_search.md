# Codex Subtask T27: PointTDEdgePivotEngine depth-1 PC-Max style search

Group: Engine point TD  
Suggested dependencies: T17, T18, T20, T21, T22, T24

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement the depth-1 version of `PointTDEdgePivotEngine`. For each feasible anchor edge e(x,y), retrieve P_left from F-labeling, traverse e at arrival time at x, retrieve P_right from B-labeling/latest-departure data, compose the full path, validate it, and insert it into the archive. Always keep the fastest path as a fallback candidate.

## Files/packages to create or modify

- `src/main/java/org/uscope/engine/PointTDEdgePivotEngine.java`
- `src/main/java/org/uscope/engine/point/PathComposer.java`
- `src/test/java/org/uscope/engine/PointTDEdgePivotEngineDepth1Test.java`

## Acceptance criteria

- Works on a point TD toy graph.
- Returns fastest path when no anchor improves score.
- All candidates satisfy budget and no-waiting semantics.
- Stats include anchors evaluated and candidates accepted/rejected.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
