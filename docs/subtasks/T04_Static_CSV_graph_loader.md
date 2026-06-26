# Codex Subtask T04: Static CSV graph loader

Group: Graph loading  
Suggested dependencies: T02, T03, T06

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement `GraphLoader` and `CsvGraphLoader` for static graphs. Support CSV files for nodes and edges. Nodes should include at minimum id, lat, lon. Edges should include id, from, to and any number of metric columns such as travel_time, distance, score, safety, scenic, risk, toll, energy. Convert static metric columns into ConstantFunction attributes.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/graph/GraphLoader.java`
- `src/main/java/org/uscope/core/graph/CsvGraphLoader.java`
- `src/test/resources/graphs/static_toy_*`
- `src/test/java/org/uscope/core/graph/CsvGraphLoaderTest.java`

## Acceptance criteria

- Loads a toy static graph from resources.
- Metric columns map to MetricId values case-insensitively.
- Missing required columns fail with a helpful error.
- Loaded graph adjacency and metrics match expected values.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
