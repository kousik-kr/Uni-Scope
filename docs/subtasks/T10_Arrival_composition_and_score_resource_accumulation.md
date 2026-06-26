# Codex Subtask T10: Arrival composition and score/resource accumulation

Group: Function algebra  
Suggested dependencies: T07, T08, T09

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement core TD path-function operations in `FunctionOps`: composeArrival(firstArrival, secondArrival), travelTimeToArrival(departureTravelTimeFunction), and addScore(pathScore, edgeScore, arrivalAtEdgeStart). The score of an edge must be evaluated at the time the path reaches the edge start. Keep the first implementation robust by evaluating over breakpoint unions and producing piecewise approximations where exact symbolic composition is difficult.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/function/FunctionOps.java`
- `src/main/java/org/uscope/core/function/CompositeArrivalFunction.java`
- `src/test/java/org/uscope/core/function/FunctionOpsCompositionTest.java`

## Acceptance criteria

- Composing two simple arrival functions returns expected arrival times.
- Adding score uses arrival-at-edge-start rather than original departure time.
- Point departure and interval departure tests both pass.
- Approximation behavior is documented and bounded where used.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
