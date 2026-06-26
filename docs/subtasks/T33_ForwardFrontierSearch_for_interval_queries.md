# Codex Subtask T33: ForwardFrontierSearch for interval queries

Group: Interval engine  
Suggested dependencies: T10, T11, T12, T19, T32

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement `ForwardFrontierSearch`. Starting at source over the departure interval, recursively expand outgoing edges, compose arrival/resource/objective functions, prevent loops via predecessor history, apply split-function pruning, apply merge-breakpoint compression, and store labels in SharedFrontierState. Terminate when all remaining domain points exceed half budget or lower-bound completion proves infeasibility. Allow one extra edge expansion after half-budget boundary.

## Files/packages to create or modify

- `src/main/java/org/uscope/engine/interval/ForwardFrontierSearch.java`
- `src/test/java/org/uscope/engine/interval/ForwardFrontierSearchTest.java`

## Acceptance criteria

- Forward labels are stored by reached node on toy interval graph.
- Split-function removes infeasible time domains.
- One-extra-edge behavior is covered by a test.
- Lower-bound termination prunes a clearly infeasible branch.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
