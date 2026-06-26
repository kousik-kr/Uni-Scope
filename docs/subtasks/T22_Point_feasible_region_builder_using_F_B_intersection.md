# Codex Subtask T22: Point feasible-region builder using F/B intersection

Group: Oracles  
Suggested dependencies: T15, T20, T21

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement `FeasibleRegion` and `FeasibleRegionBuilder` for point time-dependent queries. Run F-labeling from source and B-labeling from destination. Intersect closed node sets. Add feasible edge e(x,y) only if x and y are in the intersection, earliest-arrival labels do not exceed latest-departure labels for x and y, and the edge has at least one objective-relevant metric that can improve utility within the relevant time window.

## Files/packages to create or modify

- `src/main/java/org/uscope/oracle/FeasibleRegion.java`
- `src/main/java/org/uscope/oracle/FeasibleRegionBuilder.java`
- `src/test/java/org/uscope/oracle/FeasibleRegionBuilderPointTest.java`

## Acceptance criteria

- Toy graph feasible edge set matches hand-computed expectation.
- Zero-objective edges can be excluded when safe.
- The fastest path remains available even if no objective edge is selected.
- Stats include closed nodes and feasible edges.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
