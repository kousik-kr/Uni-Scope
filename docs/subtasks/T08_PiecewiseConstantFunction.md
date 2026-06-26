# Codex Subtask T08: PiecewiseConstantFunction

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

Implement `PiecewiseConstantFunction` for score and resource functions. Represent stepwise intervals using ordered breakpoints. `valueAt(t)` returns the value active at t. Implement min/max over intervals and expose breakpoints for interval algorithms.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/function/PiecewiseConstantFunction.java`
- `src/test/java/org/uscope/core/function/PiecewiseConstantFunctionTest.java`

## Acceptance criteria

- Step values are correct at interval starts, interiors, and boundaries.
- minValue/maxValue over ranges crossing multiple intervals are correct.
- Unsorted or duplicate breakpoints are rejected unless explicitly normalized.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
