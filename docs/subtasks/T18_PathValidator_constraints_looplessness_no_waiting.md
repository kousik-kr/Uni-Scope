# Codex Subtask T18: PathValidator: constraints, looplessness, no-waiting

Group: Validation  
Suggested dependencies: T13, T15, T17

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement `PathValidator`. It must check looplessness, source/destination match, hard constraints, no-waiting semantics, and time-domain validity. Validation must be called by archives or by engines before archive insertion. Produce per-constraint slack values for result reporting.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/path/PathValidator.java`
- `src/test/java/org/uscope/core/path/PathValidatorTest.java`

## Acceptance criteria

- Invalid loop paths are rejected.
- Constraint violations are rejected with metric-specific slack details.
- Valid paths are accepted and produce objective/resource vectors.
- Tests cover static and point TD paths.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
