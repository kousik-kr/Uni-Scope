# Codex Subtask T35: LabelPairMerger and interval path retrieval

Group: Interval engine  
Suggested dependencies: T13, T18, T32, T33, T34

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement `LabelPairMerger`. For each intersection node, align every forward label with every backward label. Use forward arrival breakpoints and backward score/resource functions to compute feasible departure times, combined objective vectors, combined resources, and full loopless paths. Validate all constraints and emit CandidatePath objects.

## Files/packages to create or modify

- `src/main/java/org/uscope/engine/interval/LabelPairMerger.java`
- `src/test/java/org/uscope/engine/interval/LabelPairMergerTest.java`

## Acceptance criteria

- Merges a hand-computable forward/backward label pair into the correct path and departure time.
- Rejects temporally incompatible or looped pairs.
- Returns best and/or multiple candidates depending on caller/archive.
- Tracks breakpoint count and approximation error.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
