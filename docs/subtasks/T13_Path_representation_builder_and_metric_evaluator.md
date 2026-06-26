# Codex Subtask T13: Path representation, builder, and metric evaluator

Group: Path  
Suggested dependencies: T02, T03, T06-T10

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement `Path`, `PathBuilder`, `PathMetrics`, and helper methods for composing edge sequences. A Path must store node IDs, edge IDs, departure time or interval metadata, and support retrieving visited node sets for looplessness checks. `PathMetrics` must evaluate objective and resource values for static and point time-dependent paths.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/path/*.java`
- `src/test/java/org/uscope/core/path/*.java`

## Acceptance criteria

- PathBuilder rejects disconnected edge sequences.
- Path can compute arrival time, travel time, and accumulated score on toy static and TD graphs.
- Visited node set catches repeated vertices.
- PathMetrics produces ResourceVector and ObjectiveVector.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
