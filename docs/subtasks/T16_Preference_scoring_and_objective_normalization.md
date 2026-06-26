# Codex Subtask T16: Preference scoring and objective normalization

Group: Archive/ranking  
Suggested dependencies: T02, T15

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement `UtilityScorer` and normalization helpers. Support weighted-sum utility, lexicographic comparison, and raw vector access for Pareto archives. For MIN objectives, benefit must increase as the raw objective decreases. For MAX objectives, benefit must increase as the raw objective increases. Support user-provided min/max and query-local bounds.

## Files/packages to create or modify

- `src/main/java/org/uscope/archive/UtilityScorer.java`
- `src/test/java/org/uscope/archive/UtilityScorerTest.java`

## Acceptance criteria

- Weighted utility handles mixed MIN and MAX objectives correctly.
- Lexicographic comparison is deterministic with tie-breaking.
- Missing normalization bounds fail clearly or fall back to documented query-local estimates.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
