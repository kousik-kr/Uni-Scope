# Codex Subtask T02: Metric identifiers, directions, types, and scalar wrappers

Group: Core metrics  
Suggested dependencies: T01

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement the metric model used by all later tasks. Create string-backed `MetricId`, enum `MetricDirection` with MIN and MAX, enum `MetricType` with RESOURCE and OBJECTIVE, and immutable scalar wrappers `MetricValue`, `ResourceVector`, and `ObjectiveVector`. Built-in metric IDs must include TRAVEL_TIME, DISTANCE, SCORE, SAFETY, SCENIC, NAVIGABILITY, RISK, TOLL, and ENERGY, while still allowing custom metric names from JSON.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/metric/*.java`
- `src/test/java/org/uscope/core/metric/*.java`

## Acceptance criteria

- Built-in and custom MetricId values work in maps and equality checks.
- ResourceVector and ObjectiveVector support get, set/with, add, compare, and serialization-friendly accessors.
- Unit tests cover MIN/MAX direction parsing and custom metric IDs.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
