# Codex Subtask T01: Project skeleton, Maven, CLI help, and package tree

Group: Foundation  
Suggested dependencies: None

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.


## Codex prompt

Create the initial Java 21 Maven project structure for `uscope`. Add packages under `org.uscope` matching these modules: core.graph, core.function, core.metric, core.path, core.query, core.result, archive, oracle, engine, engine.anchor, engine.point, engine.interval, runtime, and experiment. Implement a minimal `Main` class that supports `--help`, `--graph`, `--query`, and `--out` arguments and prints a clear usage message. Add JUnit 5 and Jackson dependencies. Configure Maven shade or jar plugin so the project can produce an executable jar.

## Files/packages to create or modify

- `pom.xml`
- `README.md`
- `configs/*.json`
- `src/main/java/org/uscope/Main.java`
- `src/test/java/org/uscope/SmokeTest.java`

## Acceptance criteria

- `mvn test` passes.
- `java -jar target/uscope.jar --help` or equivalent prints usage.
- All package directories exist with at least placeholder classes where needed.
- No algorithm logic is implemented in this task.

## Out of scope

- Do not implement unrelated engines or large optimizations in this task.
- Do not remove existing tests or weaken validation.
