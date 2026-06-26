# Codex Subtask T24: Top-level solver, engine interface, and engine selector

Group: Engine core  
Suggested dependencies: T15, T17, T18, T22

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement `SearchEngine`, `UScopeSolver`, `EngineSelector`, and `MinCostBaselineEngine` placeholders. `UScopeSolver.solve(graph, rawQuery)` must compile the query, build lower bounds/feasible region, create the correct archive, select an engine, run the engine under a Deadline, and return a SolverResult. Start with MinCostBaselineEngine returning the fastest/min-cost path.

## Files/packages to create or modify

- `src/main/java/org/uscope/engine/*.java`
- `src/main/java/org/uscope/runtime/Deadline.java`
- `src/test/java/org/uscope/engine/UScopeSolverTest.java`

## Acceptance criteria

- Simple fastest-path query returns a valid SolverResult.
- EngineSelector chooses static, point TD, interval TD, or baseline by query type.
- Deadline object can report remaining time and expiration.
- SolverResult includes status and stats.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
