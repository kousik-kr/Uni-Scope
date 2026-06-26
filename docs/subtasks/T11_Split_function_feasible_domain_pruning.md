# Codex Subtask T11: Split-function feasible-domain pruning

Group: Function optimization  
Suggested dependencies: T09, T10, T19

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement split-function pruning. Given a path arrival function, total budget, and a remaining lower-bound function or scalar lower bound to destination, return feasible FunctionDomain segments where `arrival(t) + remainingLowerBound - t <= budget`. Discard infeasible domains and preserve valid disjoint segments. This implements interval pruning before storing labels.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/function/FunctionOps.java`
- `src/main/java/org/uscope/core/function/FunctionDomain.java`
- `src/test/java/org/uscope/core/function/SplitFunctionTest.java`

## Acceptance criteria

- Toy example with arrival above y=t+B produces two feasible domains.
- Fully feasible and fully infeasible functions are handled correctly.
- Boundary intersections are computed within a small tolerance.
- Returned domains are sorted, non-overlapping, and within the original domain.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
