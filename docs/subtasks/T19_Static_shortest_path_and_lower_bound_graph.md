# Codex Subtask T19: Static shortest path and lower-bound graph

Group: Oracles  
Suggested dependencies: T03, T06, T13

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement `LowerBoundGraph` and `StaticShortestPath`. LowerBoundGraph should collapse each edge to optimistic lower-bound weights for a chosen primary resource. Implement Dijkstra first, with optional A* support when coordinates exist. Expose fastest path, distance labels, and predecessor path reconstruction.

## Files/packages to create or modify

- `src/main/java/org/uscope/oracle/LowerBoundGraph.java`
- `src/main/java/org/uscope/oracle/StaticShortestPath.java`
- `src/test/java/org/uscope/oracle/StaticShortestPathTest.java`

## Acceptance criteria

- Dijkstra returns expected paths and distances on toy graphs.
- Lower-bound graph uses min over time for TD functions.
- No path returns a documented empty/NO_PATH result.
- Predecessor reconstruction returns a valid Path.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
