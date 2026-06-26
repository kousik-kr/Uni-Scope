# Codex Subtask T21: Time-dependent B-labeling/latest-departure oracle

Group: Oracles  
Suggested dependencies: T03, T07, T13, T19

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement `TimeDependentBLabeling` for latest-departure labels to a destination by a target arrival time. Traverse incoming edges in reverse using a max heap. For each edge, solve or approximate the latest departure from its tail that reaches the current node by the label time. Store closed set, latest departure labels, and successor/predecessor reconstruction data.

## Files/packages to create or modify

- `src/main/java/org/uscope/oracle/TimeDependentBLabeling.java`
- `src/test/java/org/uscope/oracle/TimeDependentBLabelingTest.java`

## Acceptance criteria

- Computes latest departure correctly on static toy graphs.
- Handles simple piecewise-linear FIFO edge arrival functions.
- Stops when labels fall before the source departure time where applicable.
- Can reconstruct a path from any labeled node to destination.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
