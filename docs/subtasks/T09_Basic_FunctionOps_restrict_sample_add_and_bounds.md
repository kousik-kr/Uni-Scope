# Codex Subtask T09: Basic FunctionOps: restrict, sample, add, and bounds

Group: Function algebra  
Suggested dependencies: T06, T07, T08

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Create `FunctionOps` with simple correct operations: restrict a function to a domain, add two functions over a shared domain, sample a function at a fixed step, compute union of breakpoints, and compute min/max bounds over a domain. Use linear scans first. These operations will be reused by arrival composition, score accumulation, split-function, and label merging.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/function/FunctionOps.java`
- `src/test/java/org/uscope/core/function/FunctionOpsBasicTest.java`

## Acceptance criteria

- Restrict preserves values inside the new domain.
- Add works for constant, piecewise-linear, and piecewise-constant combinations on toy cases.
- Breakpoint union is sorted and deduplicated with tolerance.
- All operations have tests around boundaries.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
