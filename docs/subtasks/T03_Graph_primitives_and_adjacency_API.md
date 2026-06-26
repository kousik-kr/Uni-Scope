# Codex Subtask T03: Graph primitives and adjacency API

Group: Graph  
Suggested dependencies: T01, T02

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement immutable graph primitives: `Node`, `Edge`, `EdgeAttributes`, and `Graph`. `Graph` must provide nodeCount, edgeCount, node(id), edge(id), outgoing(nodeId), incoming(nodeId), and validation for endpoints. `EdgeAttributes` must map MetricId to TimeFunction but may initially accept ConstantFunction only through the public API.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/graph/*.java`
- `src/test/java/org/uscope/core/graph/GraphTest.java`

## Acceptance criteria

- Outgoing and incoming adjacency are correct on toy directed graphs.
- Invalid node and edge IDs produce clear exceptions.
- EdgeAttributes returns empty/missing values predictably.
- Graph is immutable after construction.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
