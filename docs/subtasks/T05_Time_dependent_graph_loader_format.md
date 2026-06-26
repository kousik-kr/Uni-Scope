# Codex Subtask T05: Time-dependent graph loader format

Group: Graph loading  
Suggested dependencies: T02, T03, T07, T08

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Extend graph loading to support time-dependent edge functions. Use a simple deterministic format: edge rows contain `metric:function_type:breakpoints`, where piecewise-linear breakpoints are `t:y;t:y;...` and piecewise-constant intervals are `t:value;t:value;...`. Document the format in README. Support travel-time functions and score/objective functions. Convert travel-time to an arrival function as needed later, but store the raw function in attributes.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/graph/CsvGraphLoader.java`
- `src/test/resources/graphs/td_toy_*`
- `src/test/java/org/uscope/core/graph/TdCsvGraphLoaderTest.java`

## Acceptance criteria

- Loads a toy TD graph with piecewise-linear travel time and piecewise-constant score.
- Rejects malformed breakpoint syntax with line/column context.
- Static and TD loading both continue to work.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
