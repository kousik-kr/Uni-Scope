# Codex Subtask T17: CandidatePath and candidate archives

Group: Archive/ranking  
Suggested dependencies: T02, T13, T16

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement `CandidatePath`, `RouteResult`, `SolverResult`, `ConstraintSlack`, and the `CandidateArchive` interface with BestCandidateArchive, TopKArchive, and EpsilonParetoArchive. Engines must call only `tryAdd`, `best`, and `results` so output mode stays hidden from search engines.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/result/*.java`
- `src/main/java/org/uscope/archive/*.java`
- `src/test/java/org/uscope/archive/*ArchiveTest.java`

## Acceptance criteria

- Best archive keeps the highest-utility candidate.
- Top-K archive returns K sorted candidates and handles ties deterministically.
- Epsilon-Pareto archive removes epsilon-dominated candidates.
- SolverResult can serialize to JSON-friendly objects.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
