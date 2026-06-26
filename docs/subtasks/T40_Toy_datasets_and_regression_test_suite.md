# Codex Subtask T40: Toy datasets and regression test suite

Group: Testing  
Suggested dependencies: T04-T39 as available

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Create a comprehensive toy dataset and regression suite. Include static, point TD, and interval TD graphs with hand-computable expected answers. Cover function evaluation, graph loading, shortest paths, F/B labeling, feasible edge set, archives, looplessness, multi-constraint validation, multi-objective ranking, split-function, merge-breakpoint, label-pair merging, deadline best-so-far, and deterministic parallel execution.

## Files/packages to create or modify

- `src/test/resources/graphs/*`
- `src/test/resources/queries/*`
- `src/test/java/org/uscope/regression/*.java`

## Acceptance criteria

- Regression tests document expected paths and scores.
- Every bug-prone operation has at least one hand-computable test.
- Tests run quickly under `mvn test`.
- Synthetic data generator, if added, uses a fixed seed.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
