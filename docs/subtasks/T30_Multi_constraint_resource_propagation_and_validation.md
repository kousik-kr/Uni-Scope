# Codex Subtask T30: Multi-constraint resource propagation and validation

Group: Constraints  
Suggested dependencies: T13, T15, T18, T27

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Add full multi-constraint support. PathMetrics and engines must propagate all additive resources requested by the query, not only travel time. Secondary constraints such as distance, risk, toll, and energy should be validated after candidate composition. Add optional safe lower-bound pruning for secondary constraints only when lower bounds prove infeasibility.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/path/PathMetrics.java`
- `src/main/java/org/uscope/core/path/PathValidator.java`
- `src/main/java/org/uscope/engine/**/*.java`
- `src/test/java/org/uscope/constraints/MultiConstraintTest.java`

## Acceptance criteria

- Queries with two or more constraints return only feasible candidates.
- Tightening a secondary constraint can change or remove the selected path.
- Stats report secondary-constraint rejections.
- No objective-direction pruning is introduced.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
