# Codex Subtask T23: Static and interval feasible filters

Group: Oracles  
Suggested dependencies: T15, T19, T22

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Extend FeasibleRegionBuilder for static and interval queries. For static queries, use shortest-distance/time bounds and optional ellipse-based spatial filtering when coordinates are available. For interval queries, build lower-bound reachability filters and expose helper bounds for interval frontier pruning; do not enumerate every departure time.

## Files/packages to create or modify

- `src/main/java/org/uscope/oracle/FeasibleRegionBuilder.java`
- `src/main/java/org/uscope/engine/anchor/AnchorGenerator.java`
- `src/test/java/org/uscope/oracle/FeasibleRegionBuilderStaticIntervalTest.java`

## Acceptance criteria

- Static toy feasible region uses lower bounds and ellipse filter when enabled.
- Interval feasible region returns lower-bound structures used by frontier searches.
- No interval implementation loops over every departure time except in tests/baselines.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
