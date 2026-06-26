# Codex Subtask T41: Documentation, examples, and limitations

Group: Documentation  
Suggested dependencies: T01-T40 as available

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Write or update README documentation. Explain the U-SCOPE problem model, graph formats, query JSON format, output JSON schema, engines, heuristic knobs, limitations, and examples. Include short examples for static multi-constraint, point TD weighted-sum, interval TD top-K, and epsilon-Pareto. Explicitly state that this is a heuristic framework and that all final candidates are validated.

## Files/packages to create or modify

- `README.md`
- `configs/example_*.json`
- `docs/*.md`

## Acceptance criteria

- A new user can run at least one example from the README.
- All heuristic parameters are explained.
- Limitations are honest: heuristic, approximate interval compression, memory growth, no waiting by default.
- Documentation matches implemented CLI and JSON schemas.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
