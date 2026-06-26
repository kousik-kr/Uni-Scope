# Codex Subtask T42: Performance instrumentation and reproducibility controls

Group: Runtime/experiments  
Suggested dependencies: T29, T37, T39

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Add performance instrumentation and reproducibility controls. Track memory use, expanded labels, generated labels, pruned labels, breakpoint counts, approximation errors, cache hit/miss rates, and wall-clock runtime. Add a global random seed for tie-breaking and score-selection hooks. Ensure result writers include enough metadata to reproduce a run.

## Files/packages to create or modify

- `src/main/java/org/uscope/runtime/SolverStats.java`
- `src/main/java/org/uscope/experiment/*.java`
- `src/test/java/org/uscope/runtime/ReproducibilityTest.java`

## Acceptance criteria

- Two runs with the same seed and one thread produce identical results.
- Stats include memory and breakpoint metrics.
- Experiment CSV includes config hash, seed, engine, thread count, and parameter values.
- Instrumentation has low overhead and can be disabled where appropriate.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
