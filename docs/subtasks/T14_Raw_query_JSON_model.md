# Codex Subtask T14: Raw query JSON model

Group: Query  
Suggested dependencies: T02

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement JSON-mappable classes `RawQuery`, `DepartureSpec`, `ConstraintSpec`, `ObjectiveSpec`, `PreferenceModel`, `OutputMode`, and `SearchParameters`. Support point and interval departure specs, budget expressions, weighted-sum/lexicographic/pareto preferences, top-K output, and all heuristic knobs from the implementation plan.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/query/*.java`
- `src/test/java/org/uscope/core/query/RawQueryParsingTest.java`
- `configs/example_*.json`

## Acceptance criteria

- Example point TD, interval TD, and static multi-constraint JSON files parse.
- Unknown fields either fail clearly or are stored only if intentionally supported.
- Defaults are documented and tested.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
