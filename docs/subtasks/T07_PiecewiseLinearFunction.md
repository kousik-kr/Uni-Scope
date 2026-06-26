# Codex Subtask T07: PiecewiseLinearFunction

Group: Function algebra  
Suggested dependencies: T06

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement `PiecewiseLinearFunction` for continuous non-decreasing FIFO-compatible functions where possible. Store ordered breakpoints and linearly interpolate between them. Provide valueAt, minValue, maxValue, domain, breakpoints, and optional validation that the function is non-decreasing for arrival-time usage.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/function/PiecewiseLinearFunction.java`
- `src/test/java/org/uscope/core/function/PiecewiseLinearFunctionTest.java`

## Acceptance criteria

- Interpolation works on exact breakpoints and interior times.
- minValue/maxValue over subintervals include boundary and internal breakpoint values.
- Out-of-domain behavior is clear and tested.
- Validation detects unsorted breakpoints.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
