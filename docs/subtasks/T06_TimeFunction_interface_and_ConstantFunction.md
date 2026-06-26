# Codex Subtask T06: TimeFunction interface and ConstantFunction

Group: Function algebra  
Suggested dependencies: T01

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement `TimeFunction`, `FunctionDomain`, `FunctionBreakpoint`, and `ConstantFunction`. The interface must provide valueAt(t), minValue(start,end), maxValue(start,end), domain(), and breakpoints(). Use double minutes as the time unit. Ensure ConstantFunction can represent static resources and static objectives.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/function/TimeFunction.java`
- `src/main/java/org/uscope/core/function/FunctionDomain.java`
- `src/main/java/org/uscope/core/function/FunctionBreakpoint.java`
- `src/main/java/org/uscope/core/function/ConstantFunction.java`
- `src/test/java/org/uscope/core/function/ConstantFunctionTest.java`

## Acceptance criteria

- ConstantFunction evaluates correctly for any t in domain.
- minValue and maxValue return the constant value.
- Domain validation catches invalid start/end.
- Tests cover finite and broad domains.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
