# Codex Subtask T31: Multi-objective output modes end-to-end

Group: Objectives  
Suggested dependencies: T16, T17, T24, T30

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Wire multi-objective preferences end-to-end through CLI, compiler, engines, archives, and result serialization. Support BEST weighted-sum, TOP_K weighted-sum, lexicographic ranking, and EPSILON_PARETO. Ensure all result objects include raw objective vectors, normalized benefits, utility where applicable, and constraint slacks.

## Files/packages to create or modify

- `src/main/java/org/uscope/archive/*.java`
- `src/main/java/org/uscope/core/result/*.java`
- `src/main/java/org/uscope/engine/*.java`
- `src/test/java/org/uscope/objectives/MultiObjectiveOutputTest.java`

## Acceptance criteria

- Same candidate set can yield different outputs under weighted vs lexicographic preference.
- Epsilon-Pareto returns multiple trade-off candidates on a toy graph.
- Top-K output is sorted and deterministic.
- Result JSON exposes raw and normalized objective values.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
