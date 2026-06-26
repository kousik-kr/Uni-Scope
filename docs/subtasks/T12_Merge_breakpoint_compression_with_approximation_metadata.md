# Codex Subtask T12: Merge-breakpoint compression with approximation metadata

Group: Function optimization  
Suggested dependencies: T07, T08, T09

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement `FunctionCompressor.mergeBreakpoints`. Nearby breakpoints within a tolerance window should be clustered. Keep boundary breakpoints and merge/remap interior breakpoints while recording the maximum arrival-time approximation error. For score functions, provide deterministic score selection first, then leave a hook for roulette-wheel score selection.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/function/FunctionCompressor.java`
- `src/main/java/org/uscope/core/function/CompressionResult.java`
- `src/test/java/org/uscope/core/function/FunctionCompressorTest.java`

## Acceptance criteria

- Breakpoint count decreases on clustered toy functions.
- Compression with tolerance 0 leaves the function unchanged.
- Maximum approximation error is computed and exposed.
- Compression is deterministic under a fixed seed/config.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
