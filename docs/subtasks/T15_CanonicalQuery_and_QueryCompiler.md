# Codex Subtask T15: CanonicalQuery and QueryCompiler

Group: Query  
Suggested dependencies: T02, T13, T14, T19

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Implement `CanonicalQuery` and `QueryCompiler`. Resolve budget expressions such as FASTEST_PLUS_PERCENT, FASTEST_PLUS_ABSOLUTE, SHORTEST_MULTIPLIER, and ABSOLUTE. Select exactly one primary additive resource, normalize point departure as an interval with start=end where helpful, compile constraints into canonical upper-bound checks, and preserve objective directions only for ranking.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/query/CanonicalQuery.java`
- `src/main/java/org/uscope/core/query/QueryCompiler.java`
- `src/test/java/org/uscope/core/query/QueryCompilerTest.java`

## Acceptance criteria

- Compiler rejects queries with zero or multiple primary resources unless a default is documented.
- Budget expressions resolve on toy graphs.
- Objective MIN/MAX is not converted into pruning rules.
- CanonicalQuery exposes all search parameters and output settings.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
