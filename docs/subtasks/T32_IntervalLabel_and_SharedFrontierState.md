# Codex Subtask T32: IntervalLabel and SharedFrontierState

Group: Interval engine  
Suggested dependencies: T10, T11, T12, T13

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement interval-specific data structures: `IntervalLabel`, `SharedFrontierState`, and label metadata. Forward labels store current node, arrival/resource/objective functions from source, predecessor path, domain, and extra-expansion flag. Backward labels store current node, functions toward destination, successor path, domain, and extra-expansion flag. SharedFrontierState must store concurrent forward/backward maps and an intersection set.

## Files/packages to create or modify

- `src/main/java/org/uscope/engine/interval/IntervalLabel.java`
- `src/main/java/org/uscope/engine/interval/SharedFrontierState.java`
- `src/test/java/org/uscope/engine/interval/SharedFrontierStateTest.java`

## Acceptance criteria

- Labels can be added and retrieved by node.
- Intersection is detected when both directions reach the same node.
- Metadata includes approximation error and breakpoint counts.
- Concurrent insertion test does not lose labels.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
