# Codex Subtask T39: Experiment harness and sweep configs

Group: Experiments  
Suggested dependencies: T38

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement `BatchRunner` and `ExperimentConfig`. The harness must run config sweeps over overhead, interval width, number of objectives, number of constraints, constraint tightness, recursion depth, thread count, merge-breakpoint tolerance, and output mode. Each run writes JSON and summary CSV rows with query id, dataset, engine, runtime, utility, raw objectives, constraint slacks, path length, breakpoint count, memory, and status.

## Files/packages to create or modify

- `src/main/java/org/uscope/experiment/BatchRunner.java`
- `src/main/java/org/uscope/experiment/ExperimentConfig.java`
- `configs/experiments/*.json`
- `src/test/java/org/uscope/experiment/BatchRunnerTest.java`

## Acceptance criteria

- BatchRunner executes at least two toy queries and writes summary CSV.
- Sweep parameters expand deterministically.
- Failed queries are recorded without aborting the entire batch unless configured.
- README documents how to run experiments.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
