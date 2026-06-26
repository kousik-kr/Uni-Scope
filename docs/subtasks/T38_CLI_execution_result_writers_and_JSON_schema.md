# Codex Subtask T38: CLI execution, result writers, and JSON schema

Group: CLI/output  
Suggested dependencies: T14, T24, T31

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Complete the command-line interface. `Main` must load graph and query files, call UScopeSolver, and write output JSON. Implement `JsonResultWriter` and `CsvResultWriter` with the schema from the implementation plan: status, engine, runtimeMillis, path, departureTime, arrivalTime, utility, objectives, normalizedBenefits, constraints, and stats.

## Files/packages to create or modify

- `src/main/java/org/uscope/Main.java`
- `src/main/java/org/uscope/experiment/JsonResultWriter.java`
- `src/main/java/org/uscope/experiment/CsvResultWriter.java`
- `src/test/java/org/uscope/cli/CliIntegrationTest.java`

## Acceptance criteria

- CLI can run an example static query end-to-end.
- JSON output validates required fields.
- CSV writer emits stable headers.
- Errors return clear status and nonzero exit where appropriate.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
