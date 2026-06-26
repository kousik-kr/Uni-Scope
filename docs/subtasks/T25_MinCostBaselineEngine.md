# Codex Subtask T25: MinCostBaselineEngine

Group: Engine baseline  
Suggested dependencies: T18, T19, T24

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Fully implement `MinCostBaselineEngine`. It should solve simple minimization or fallback queries by returning the min-cost/fastest path under the primary resource and validating all constraints. This engine is also used as a seed path generator for recursive engines.

## Files/packages to create or modify

- `src/main/java/org/uscope/engine/MinCostBaselineEngine.java`
- `src/test/java/org/uscope/engine/MinCostBaselineEngineTest.java`

## Acceptance criteria

- Returns fastest path on static and point TD toy queries.
- Rejects or returns NO_FEASIBLE_PATH when fastest path violates non-primary constraints.
- Provides objective/resource vectors and constraint slack in result.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
