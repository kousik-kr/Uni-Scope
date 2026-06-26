# U-SCOPE Codex Subtask Breakdown

This file splits the U-SCOPE implementation prompt into small Codex-ready tasks. The split is intentionally fine-grained: 42 tasks instead of the original 13 milestones. Each task is designed to be implemented as a small PR with its own tests.

## Research implementation anchors

The tasks reflect the unified framework plan derived from: static Spatial-RG/Parallel-Spatial-RG, point TD SCOPE, interval iSCOPE, PC-Max, and interval bidirectional BiSCOPE. The implementation keeps the central design principle: feasibility and validation are separate from multi-objective ranking.

## How to use this file with Codex

1. Start with T01.
2. Then create short implementation branches/PRs for each task.
3. For each task, paste only that task's prompt into Codex.
4. Require Codex to run `mvn test` and show changed files.
5. Do not let Codex combine unrelated tasks unless the dependency is trivial.

## Task index

- **T01** — Project skeleton, Maven, CLI help, and package tree (Foundation); deps: None
- **T02** — Metric identifiers, directions, types, and scalar wrappers (Core metrics); deps: T01
- **T03** — Graph primitives and adjacency API (Graph); deps: T01, T02
- **T04** — Static CSV graph loader (Graph loading); deps: T02, T03, T06
- **T05** — Time-dependent graph loader format (Graph loading); deps: T02, T03, T07, T08
- **T06** — TimeFunction interface and ConstantFunction (Function algebra); deps: T01
- **T07** — PiecewiseLinearFunction (Function algebra); deps: T06
- **T08** — PiecewiseConstantFunction (Function algebra); deps: T06
- **T09** — Basic FunctionOps: restrict, sample, add, and bounds (Function algebra); deps: T06, T07, T08
- **T10** — Arrival composition and score/resource accumulation (Function algebra); deps: T07, T08, T09
- **T11** — Split-function feasible-domain pruning (Function optimization); deps: T09, T10, T19
- **T12** — Merge-breakpoint compression with approximation metadata (Function optimization); deps: T07, T08, T09
- **T13** — Path representation, builder, and metric evaluator (Path); deps: T02, T03, T06-T10
- **T14** — Raw query JSON model (Query); deps: T02
- **T15** — CanonicalQuery and QueryCompiler (Query); deps: T02, T13, T14, T19
- **T16** — Preference scoring and objective normalization (Archive/ranking); deps: T02, T15
- **T17** — CandidatePath and candidate archives (Archive/ranking); deps: T02, T13, T16
- **T18** — PathValidator: constraints, looplessness, no-waiting (Validation); deps: T13, T15, T17
- **T19** — Static shortest path and lower-bound graph (Oracles); deps: T03, T06, T13
- **T20** — Time-dependent F-labeling oracle (Oracles); deps: T03, T07, T13, T19
- **T21** — Time-dependent B-labeling/latest-departure oracle (Oracles); deps: T03, T07, T13, T19
- **T22** — Point feasible-region builder using F/B intersection (Oracles); deps: T15, T20, T21
- **T23** — Static and interval feasible filters (Oracles); deps: T15, T19, T22
- **T24** — Top-level solver, engine interface, and engine selector (Engine core); deps: T15, T17, T18, T22
- **T25** — MinCostBaselineEngine (Engine baseline); deps: T18, T19, T24
- **T26** — StaticRecursiveEngine with spatial recursive greedy search (Engine static); deps: T13, T18, T19, T23, T24
- **T27** — PointTDEdgePivotEngine depth-1 PC-Max style search (Engine point TD); deps: T17, T18, T20, T21, T22, T24
- **T28** — Recursive Point TD engine with pivot enumeration (Engine point TD); deps: T27, T29
- **T29** — MemoizationCache and solver statistics (Runtime); deps: T20, T21, T24
- **T30** — Multi-constraint resource propagation and validation (Constraints); deps: T13, T15, T18, T27
- **T31** — Multi-objective output modes end-to-end (Objectives); deps: T16, T17, T24, T30
- **T32** — IntervalLabel and SharedFrontierState (Interval engine); deps: T10, T11, T12, T13
- **T33** — ForwardFrontierSearch for interval queries (Interval engine); deps: T10, T11, T12, T19, T32
- **T34** — BackwardFrontierSearch for interval queries (Interval engine); deps: T10, T11, T12, T19, T32
- **T35** — LabelPairMerger and interval path retrieval (Interval engine); deps: T13, T18, T32, T33, T34
- **T36** — IntervalBidirectionalEngine orchestration (Interval engine); deps: T24, T32, T33, T34, T35
- **T37** — Parallel runtime and deterministic scheduling (Runtime/parallel); deps: T26, T28, T36
- **T38** — CLI execution, result writers, and JSON schema (CLI/output); deps: T14, T24, T31
- **T39** — Experiment harness and sweep configs (Experiments); deps: T38
- **T40** — Toy datasets and regression test suite (Testing); deps: T04-T39 as available
- **T41** — Documentation, examples, and limitations (Documentation); deps: T01-T40 as available
- **T42** — Performance instrumentation and reproducibility controls (Runtime/experiments); deps: T29, T37, T39

---

# T01: Project skeleton, Maven, CLI help, and package tree

**Group:** Foundation  
**Suggested dependencies:** None

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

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

---

# T02: Metric identifiers, directions, types, and scalar wrappers

**Group:** Core metrics  
**Suggested dependencies:** T01

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement the metric model used by all later tasks. Create string-backed `MetricId`, enum `MetricDirection` with MIN and MAX, enum `MetricType` with RESOURCE and OBJECTIVE, and immutable scalar wrappers `MetricValue`, `ResourceVector`, and `ObjectiveVector`. Built-in metric IDs must include TRAVEL_TIME, DISTANCE, SCORE, SAFETY, SCENIC, NAVIGABILITY, RISK, TOLL, and ENERGY, while still allowing custom metric names from JSON.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/metric/*.java`
- `src/test/java/org/uscope/core/metric/*.java`

## Acceptance criteria

- Built-in and custom MetricId values work in maps and equality checks.
- ResourceVector and ObjectiveVector support get, set/with, add, compare, and serialization-friendly accessors.
- Unit tests cover MIN/MAX direction parsing and custom metric IDs.

---

# T03: Graph primitives and adjacency API

**Group:** Graph  
**Suggested dependencies:** T01, T02

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement immutable graph primitives: `Node`, `Edge`, `EdgeAttributes`, and `Graph`. `Graph` must provide nodeCount, edgeCount, node(id), edge(id), outgoing(nodeId), incoming(nodeId), and validation for endpoints. `EdgeAttributes` must map MetricId to TimeFunction but may initially accept ConstantFunction only through the public API.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/graph/*.java`
- `src/test/java/org/uscope/core/graph/GraphTest.java`

## Acceptance criteria

- Outgoing and incoming adjacency are correct on toy directed graphs.
- Invalid node and edge IDs produce clear exceptions.
- EdgeAttributes returns empty/missing values predictably.
- Graph is immutable after construction.

---

# T04: Static CSV graph loader

**Group:** Graph loading  
**Suggested dependencies:** T02, T03, T06

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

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

---

# T05: Time-dependent graph loader format

**Group:** Graph loading  
**Suggested dependencies:** T02, T03, T07, T08

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Extend graph loading to support time-dependent edge functions. Use a simple deterministic format: edge rows contain `metric:function_type:breakpoints`, where piecewise-linear breakpoints are `t:y;t:y;...` and piecewise-constant intervals are `t:value;t:value;...`. Document the format in README. Support travel-time functions and score/objective functions. Convert travel-time to an arrival function as needed later, but store the raw function in attributes.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/graph/CsvGraphLoader.java`
- `src/test/resources/graphs/td_toy_*`
- `src/test/java/org/uscope/core/graph/TdCsvGraphLoaderTest.java`

## Acceptance criteria

- Loads a toy TD graph with piecewise-linear travel time and piecewise-constant score.
- Rejects malformed breakpoint syntax with line/column context.
- Static and TD loading both continue to work.

---

# T06: TimeFunction interface and ConstantFunction

**Group:** Function algebra  
**Suggested dependencies:** T01

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement `TimeFunction`, `FunctionDomain`, `FunctionBreakpoint`, and `ConstantFunction`. The interface must provide valueAt(t), minValue(start,end), maxValue(start,end), domain(), and breakpoints(). Use double minutes as the time unit. Ensure ConstantFunction can represent static resources and static objectives.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/function/TimeFunction.java`
- `src/main/java/org/uscope/core/function/FunctionDomain.java`
- `src/main/java/org/uscope/core/function/FunctionBreakpoint.java`
- `src/main/java/org/uscope/core/function/ConstantFunction.java`
- `src/test/java/org/uscope/core/function/ConstantFunctionTest.java`

## Acceptance criteria

- ConstantFunction evaluates correctly for any t in domain.
- minValue and maxValue return the constant value.
- Domain validation catches invalid start/end.
- Tests cover finite and broad domains.

---

# T07: PiecewiseLinearFunction

**Group:** Function algebra  
**Suggested dependencies:** T06

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement `PiecewiseLinearFunction` for continuous non-decreasing FIFO-compatible functions where possible. Store ordered breakpoints and linearly interpolate between them. Provide valueAt, minValue, maxValue, domain, breakpoints, and optional validation that the function is non-decreasing for arrival-time usage.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/function/PiecewiseLinearFunction.java`
- `src/test/java/org/uscope/core/function/PiecewiseLinearFunctionTest.java`

## Acceptance criteria

- Interpolation works on exact breakpoints and interior times.
- minValue/maxValue over subintervals include boundary and internal breakpoint values.
- Out-of-domain behavior is clear and tested.
- Validation detects unsorted breakpoints.

---

# T08: PiecewiseConstantFunction

**Group:** Function algebra  
**Suggested dependencies:** T06

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement `PiecewiseConstantFunction` for score and resource functions. Represent stepwise intervals using ordered breakpoints. `valueAt(t)` returns the value active at t. Implement min/max over intervals and expose breakpoints for interval algorithms.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/function/PiecewiseConstantFunction.java`
- `src/test/java/org/uscope/core/function/PiecewiseConstantFunctionTest.java`

## Acceptance criteria

- Step values are correct at interval starts, interiors, and boundaries.
- minValue/maxValue over ranges crossing multiple intervals are correct.
- Unsorted or duplicate breakpoints are rejected unless explicitly normalized.

---

# T09: Basic FunctionOps: restrict, sample, add, and bounds

**Group:** Function algebra  
**Suggested dependencies:** T06, T07, T08

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Create `FunctionOps` with simple correct operations: restrict a function to a domain, add two functions over a shared domain, sample a function at a fixed step, compute union of breakpoints, and compute min/max bounds over a domain. Use linear scans first. These operations will be reused by arrival composition, score accumulation, split-function, and label merging.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/function/FunctionOps.java`
- `src/test/java/org/uscope/core/function/FunctionOpsBasicTest.java`

## Acceptance criteria

- Restrict preserves values inside the new domain.
- Add works for constant, piecewise-linear, and piecewise-constant combinations on toy cases.
- Breakpoint union is sorted and deduplicated with tolerance.
- All operations have tests around boundaries.

---

# T10: Arrival composition and score/resource accumulation

**Group:** Function algebra  
**Suggested dependencies:** T07, T08, T09

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement core TD path-function operations in `FunctionOps`: composeArrival(firstArrival, secondArrival), travelTimeToArrival(departureTravelTimeFunction), and addScore(pathScore, edgeScore, arrivalAtEdgeStart). The score of an edge must be evaluated at the time the path reaches the edge start. Keep the first implementation robust by evaluating over breakpoint unions and producing piecewise approximations where exact symbolic composition is difficult.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/function/FunctionOps.java`
- `src/main/java/org/uscope/core/function/CompositeArrivalFunction.java`
- `src/test/java/org/uscope/core/function/FunctionOpsCompositionTest.java`

## Acceptance criteria

- Composing two simple arrival functions returns expected arrival times.
- Adding score uses arrival-at-edge-start rather than original departure time.
- Point departure and interval departure tests both pass.
- Approximation behavior is documented and bounded where used.

---

# T11: Split-function feasible-domain pruning

**Group:** Function optimization  
**Suggested dependencies:** T09, T10, T19

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement split-function pruning. Given a path arrival function, total budget, and a remaining lower-bound function or scalar lower bound to destination, return feasible FunctionDomain segments where `arrival(t) + remainingLowerBound - t <= budget`. Discard infeasible domains and preserve valid disjoint segments. This implements interval pruning before storing labels.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/function/FunctionOps.java`
- `src/main/java/org/uscope/core/function/FunctionDomain.java`
- `src/test/java/org/uscope/core/function/SplitFunctionTest.java`

## Acceptance criteria

- Toy example with arrival above y=t+B produces two feasible domains.
- Fully feasible and fully infeasible functions are handled correctly.
- Boundary intersections are computed within a small tolerance.
- Returned domains are sorted, non-overlapping, and within the original domain.

---

# T12: Merge-breakpoint compression with approximation metadata

**Group:** Function optimization  
**Suggested dependencies:** T07, T08, T09

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement `FunctionCompressor.mergeBreakpoints`. Nearby breakpoints within a tolerance window should be clustered. Keep boundary breakpoints and merge/remap interior breakpoints while recording the maximum arrival-time approximation error. For score functions, provide deterministic score selection first, then leave a hook for roulette-wheel score selection.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/function/FunctionCompressor.java`
- `src/main/java/org/uscope/core/function/CompressionResult.java`
- `src/test/java/org/uscope/core/function/FunctionCompressorTest.java`

## Acceptance criteria

- Breakpoint count decreases on clustered toy functions.
- Compression with tolerance 0 leaves the function unchanged.
- Maximum approximation error is computed and exposed.
- Compression is deterministic under a fixed seed/config.

---

# T13: Path representation, builder, and metric evaluator

**Group:** Path  
**Suggested dependencies:** T02, T03, T06-T10

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement `Path`, `PathBuilder`, `PathMetrics`, and helper methods for composing edge sequences. A Path must store node IDs, edge IDs, departure time or interval metadata, and support retrieving visited node sets for looplessness checks. `PathMetrics` must evaluate objective and resource values for static and point time-dependent paths.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/path/*.java`
- `src/test/java/org/uscope/core/path/*.java`

## Acceptance criteria

- PathBuilder rejects disconnected edge sequences.
- Path can compute arrival time, travel time, and accumulated score on toy static and TD graphs.
- Visited node set catches repeated vertices.
- PathMetrics produces ResourceVector and ObjectiveVector.

---

# T14: Raw query JSON model

**Group:** Query  
**Suggested dependencies:** T02

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement JSON-mappable classes `RawQuery`, `DepartureSpec`, `ConstraintSpec`, `ObjectiveSpec`, `PreferenceModel`, `OutputMode`, and `SearchParameters`. Support point and interval departure specs, budget expressions, weighted-sum/lexicographic/pareto preferences, top-K output, and all heuristic knobs from the implementation plan.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/query/*.java`
- `src/test/java/org/uscope/core/query/RawQueryParsingTest.java`
- `configs/example_*.json`

## Acceptance criteria

- Example point TD, interval TD, and static multi-constraint JSON files parse.
- Unknown fields either fail clearly or are stored only if intentionally supported.
- Defaults are documented and tested.

---

# T15: CanonicalQuery and QueryCompiler

**Group:** Query  
**Suggested dependencies:** T02, T13, T14, T19

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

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

---

# T16: Preference scoring and objective normalization

**Group:** Archive/ranking  
**Suggested dependencies:** T02, T15

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement `UtilityScorer` and normalization helpers. Support weighted-sum utility, lexicographic comparison, and raw vector access for Pareto archives. For MIN objectives, benefit must increase as the raw objective decreases. For MAX objectives, benefit must increase as the raw objective increases. Support user-provided min/max and query-local bounds.

## Files/packages to create or modify

- `src/main/java/org/uscope/archive/UtilityScorer.java`
- `src/test/java/org/uscope/archive/UtilityScorerTest.java`

## Acceptance criteria

- Weighted utility handles mixed MIN and MAX objectives correctly.
- Lexicographic comparison is deterministic with tie-breaking.
- Missing normalization bounds fail clearly or fall back to documented query-local estimates.

---

# T17: CandidatePath and candidate archives

**Group:** Archive/ranking  
**Suggested dependencies:** T02, T13, T16

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement `CandidatePath`, `RouteResult`, `SolverResult`, `ConstraintSlack`, and the `CandidateArchive` interface with BestCandidateArchive, TopKArchive, and EpsilonParetoArchive. Engines must call only `tryAdd`, `best`, and `results` so output mode stays hidden from search engines.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/result/*.java`
- `src/main/java/org/uscope/archive/*.java`
- `src/test/java/org/uscope/archive/*ArchiveTest.java`

## Acceptance criteria

- Best archive keeps the highest-utility candidate.
- Top-K archive returns K sorted candidates and handles ties deterministically.
- Epsilon-Pareto archive removes epsilon-dominated candidates.
- SolverResult can serialize to JSON-friendly objects.

---

# T18: PathValidator: constraints, looplessness, no-waiting

**Group:** Validation  
**Suggested dependencies:** T13, T15, T17

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement `PathValidator`. It must check looplessness, source/destination match, hard constraints, no-waiting semantics, and time-domain validity. Validation must be called by archives or by engines before archive insertion. Produce per-constraint slack values for result reporting.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/path/PathValidator.java`
- `src/test/java/org/uscope/core/path/PathValidatorTest.java`

## Acceptance criteria

- Invalid loop paths are rejected.
- Constraint violations are rejected with metric-specific slack details.
- Valid paths are accepted and produce objective/resource vectors.
- Tests cover static and point TD paths.

---

# T19: Static shortest path and lower-bound graph

**Group:** Oracles  
**Suggested dependencies:** T03, T06, T13

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement `LowerBoundGraph` and `StaticShortestPath`. LowerBoundGraph should collapse each edge to optimistic lower-bound weights for a chosen primary resource. Implement Dijkstra first, with optional A* support when coordinates exist. Expose fastest path, distance labels, and predecessor path reconstruction.

## Files/packages to create or modify

- `src/main/java/org/uscope/oracle/LowerBoundGraph.java`
- `src/main/java/org/uscope/oracle/StaticShortestPath.java`
- `src/test/java/org/uscope/oracle/StaticShortestPathTest.java`

## Acceptance criteria

- Dijkstra returns expected paths and distances on toy graphs.
- Lower-bound graph uses min over time for TD functions.
- No path returns a documented empty/NO_PATH result.
- Predecessor reconstruction returns a valid Path.

---

# T20: Time-dependent F-labeling oracle

**Group:** Oracles  
**Suggested dependencies:** T03, T07, T13, T19

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement `TimeDependentFLabeling`. For a source, point departure time, primary budget, and graph, compute earliest-arrival labels using FIFO time-dependent relaxation. Terminate when the queue top exceeds departure+budget or the queue is empty. Store closed node set, earliest arrival values, and predecessor paths for reconstruction.

## Files/packages to create or modify

- `src/main/java/org/uscope/oracle/TimeDependentFLabeling.java`
- `src/main/java/org/uscope/oracle/Label.java`
- `src/test/java/org/uscope/oracle/TimeDependentFLabelingTest.java`

## Acceptance criteria

- Works on static toy graph as a degenerate TD graph.
- Respects piecewise travel-time functions and FIFO relaxation.
- Budget-limited closure excludes nodes beyond deadline.
- Predecessor path reconstructs the earliest-arrival path.

---

# T21: Time-dependent B-labeling/latest-departure oracle

**Group:** Oracles  
**Suggested dependencies:** T03, T07, T13, T19

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement `TimeDependentBLabeling` for latest-departure labels to a destination by a target arrival time. Traverse incoming edges in reverse using a max heap. For each edge, solve or approximate the latest departure from its tail that reaches the current node by the label time. Store closed set, latest departure labels, and successor/predecessor reconstruction data.

## Files/packages to create or modify

- `src/main/java/org/uscope/oracle/TimeDependentBLabeling.java`
- `src/test/java/org/uscope/oracle/TimeDependentBLabelingTest.java`

## Acceptance criteria

- Computes latest departure correctly on static toy graphs.
- Handles simple piecewise-linear FIFO edge arrival functions.
- Stops when labels fall before the source departure time where applicable.
- Can reconstruct a path from any labeled node to destination.

---

# T22: Point feasible-region builder using F/B intersection

**Group:** Oracles  
**Suggested dependencies:** T15, T20, T21

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement `FeasibleRegion` and `FeasibleRegionBuilder` for point time-dependent queries. Run F-labeling from source and B-labeling from destination. Intersect closed node sets. Add feasible edge e(x,y) only if x and y are in the intersection, earliest-arrival labels do not exceed latest-departure labels for x and y, and the edge has at least one objective-relevant metric that can improve utility within the relevant time window.

## Files/packages to create or modify

- `src/main/java/org/uscope/oracle/FeasibleRegion.java`
- `src/main/java/org/uscope/oracle/FeasibleRegionBuilder.java`
- `src/test/java/org/uscope/oracle/FeasibleRegionBuilderPointTest.java`

## Acceptance criteria

- Toy graph feasible edge set matches hand-computed expectation.
- Zero-objective edges can be excluded when safe.
- The fastest path remains available even if no objective edge is selected.
- Stats include closed nodes and feasible edges.

---

# T23: Static and interval feasible filters

**Group:** Oracles  
**Suggested dependencies:** T15, T19, T22

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Extend FeasibleRegionBuilder for static and interval queries. For static queries, use shortest-distance/time bounds and optional ellipse-based spatial filtering when coordinates are available. For interval queries, build lower-bound reachability filters and expose helper bounds for interval frontier pruning; do not enumerate every departure time.

## Files/packages to create or modify

- `src/main/java/org/uscope/oracle/FeasibleRegionBuilder.java`
- `src/main/java/org/uscope/engine/anchor/AnchorGenerator.java`
- `src/test/java/org/uscope/oracle/FeasibleRegionBuilderStaticIntervalTest.java`

## Acceptance criteria

- Static toy feasible region uses lower bounds and ellipse filter when enabled.
- Interval feasible region returns lower-bound structures used by frontier searches.
- No interval implementation loops over every departure time except in tests/baselines.

---

# T24: Top-level solver, engine interface, and engine selector

**Group:** Engine core  
**Suggested dependencies:** T15, T17, T18, T22

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement `SearchEngine`, `UScopeSolver`, `EngineSelector`, and `MinCostBaselineEngine` placeholders. `UScopeSolver.solve(graph, rawQuery)` must compile the query, build lower bounds/feasible region, create the correct archive, select an engine, run the engine under a Deadline, and return a SolverResult. Start with MinCostBaselineEngine returning the fastest/min-cost path.

## Files/packages to create or modify

- `src/main/java/org/uscope/engine/*.java`
- `src/main/java/org/uscope/runtime/Deadline.java`
- `src/test/java/org/uscope/engine/UScopeSolverTest.java`

## Acceptance criteria

- Simple fastest-path query returns a valid SolverResult.
- EngineSelector chooses static, point TD, interval TD, or baseline by query type.
- Deadline object can report remaining time and expiration.
- SolverResult includes status and stats.

---

# T25: MinCostBaselineEngine

**Group:** Engine baseline  
**Suggested dependencies:** T18, T19, T24

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Fully implement `MinCostBaselineEngine`. It should solve simple minimization or fallback queries by returning the min-cost/fastest path under the primary resource and validating all constraints. This engine is also used as a seed path generator for recursive engines.

## Files/packages to create or modify

- `src/main/java/org/uscope/engine/MinCostBaselineEngine.java`
- `src/test/java/org/uscope/engine/MinCostBaselineEngineTest.java`

## Acceptance criteria

- Returns fastest path on static and point TD toy queries.
- Rejects or returns NO_FEASIBLE_PATH when fastest path violates non-primary constraints.
- Provides objective/resource vectors and constraint slack in result.

---

# T26: StaticRecursiveEngine with spatial recursive greedy search

**Group:** Engine static  
**Suggested dependencies:** T13, T18, T19, T23, T24

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement `StaticRecursiveEngine` as the static recursive greedy engine inspired by Spatial-RG. Start from the shortest path between u and v. For positive-score anchor edges inside an ellipse or lower-bound feasible region, recursively compute left and right subpaths for feasible budget splits. Compose P_left + edge + P_right, enforce looplessness, validate constraints, and add candidates to the archive.

## Files/packages to create or modify

- `src/main/java/org/uscope/engine/StaticRecursiveEngine.java`
- `src/main/java/org/uscope/engine/anchor/*.java`
- `src/test/java/org/uscope/engine/StaticRecursiveEngineTest.java`

## Acceptance criteria

- Depth 1 improves or matches the shortest path on a toy graph with a high-score detour.
- Loopless composition rejects repeated vertices.
- Budget split enumeration is configurable.
- Deadline returns best-so-far.

---

# T27: PointTDEdgePivotEngine depth-1 PC-Max style search

**Group:** Engine point TD  
**Suggested dependencies:** T17, T18, T20, T21, T22, T24

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement the depth-1 version of `PointTDEdgePivotEngine`. For each feasible anchor edge e(x,y), retrieve P_left from F-labeling, traverse e at arrival time at x, retrieve P_right from B-labeling/latest-departure data, compose the full path, validate it, and insert it into the archive. Always keep the fastest path as a fallback candidate.

## Files/packages to create or modify

- `src/main/java/org/uscope/engine/PointTDEdgePivotEngine.java`
- `src/main/java/org/uscope/engine/point/PathComposer.java`
- `src/test/java/org/uscope/engine/PointTDEdgePivotEngineDepth1Test.java`

## Acceptance criteria

- Works on a point TD toy graph.
- Returns fastest path when no anchor improves score.
- All candidates satisfy budget and no-waiting semantics.
- Stats include anchors evaluated and candidates accepted/rejected.

---

# T28: Recursive Point TD engine with pivot enumeration

**Group:** Engine point TD  
**Suggested dependencies:** T27, T29

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Extend `PointTDEdgePivotEngine` to support recursion depth greater than 1. Implement `PivotEnumerator` to enumerate feasible temporal/budget pivots for an anchor edge. Recursively solve the left subproblem and right subproblem, align right departure with the arrival over the anchor edge, compose paths, validate looplessness and constraints, and update the archive.

## Files/packages to create or modify

- `src/main/java/org/uscope/engine/point/PivotEnumerator.java`
- `src/main/java/org/uscope/engine/PointTDEdgePivotEngine.java`
- `src/test/java/org/uscope/engine/PointTDEdgePivotEngineRecursiveTest.java`

## Acceptance criteria

- Depth 2 returns utility greater than or equal to depth 1 on constructed toy graph.
- Recursive calls respect updated departure and remaining budget.
- No repeated vertices in returned path.
- Deadline expiration returns the best candidate found so far.

---

# T29: MemoizationCache and solver statistics

**Group:** Runtime  
**Suggested dependencies:** T20, T21, T24

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement `MemoizationCache` for repeated shortest-path, F-labeling, B-labeling, feasible-region, and subproblem results. Implement `SolverStats` with counters for nodes expanded, anchors evaluated, candidates generated/accepted, constraint rejections, breakpoints processed, tasks, and cache hits/misses. Wire stats into existing engines without changing behavior.

## Files/packages to create or modify

- `src/main/java/org/uscope/runtime/MemoizationCache.java`
- `src/main/java/org/uscope/runtime/SolverStats.java`
- `src/test/java/org/uscope/runtime/MemoizationCacheTest.java`

## Acceptance criteria

- Repeated identical oracle calls produce cache hits.
- Stats appear in SolverResult JSON.
- Cache keys include graph/query/subproblem/departure/budget/depth.
- Cache can be disabled by config for reproducibility.

---

# T30: Multi-constraint resource propagation and validation

**Group:** Constraints  
**Suggested dependencies:** T13, T15, T18, T27

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Add full multi-constraint support. PathMetrics and engines must propagate all additive resources requested by the query, not only travel time. Secondary constraints such as distance, risk, toll, and energy should be validated after candidate composition. Add optional safe lower-bound pruning for secondary constraints only when lower bounds prove infeasibility.

## Files/packages to create or modify

- `src/main/java/org/uscope/core/path/PathMetrics.java`
- `src/main/java/org/uscope/core/path/PathValidator.java`
- `src/main/java/org/uscope/engine/**/*.java`
- `src/test/java/org/uscope/constraints/MultiConstraintTest.java`

## Acceptance criteria

- Queries with two or more constraints return only feasible candidates.
- Tightening a secondary constraint can change or remove the selected path.
- Stats report secondary-constraint rejections.
- No objective-direction pruning is introduced.

---

# T31: Multi-objective output modes end-to-end

**Group:** Objectives  
**Suggested dependencies:** T16, T17, T24, T30

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Wire multi-objective preferences end-to-end through CLI, compiler, engines, archives, and result serialization. Support BEST weighted-sum, TOP_K weighted-sum, lexicographic ranking, and EPSILON_PARETO. Ensure all result objects include raw objective vectors, normalized benefits, utility where applicable, and constraint slacks.

## Files/packages to create or modify

- `src/main/java/org/uscope/archive/*.java`
- `src/main/java/org/uscope/core/result/*.java`
- `src/main/java/org/uscope/engine/*.java`
- `src/test/java/org/uscope/objectives/MultiObjectiveOutputTest.java`

## Acceptance criteria

- Same candidate set can yield different outputs under weighted vs lexicographic preference.
- Epsilon-Pareto returns multiple trade-off candidates on a toy graph.
- Top-K output is sorted and deterministic.
- Result JSON exposes raw and normalized objective values.

---

# T32: IntervalLabel and SharedFrontierState

**Group:** Interval engine  
**Suggested dependencies:** T10, T11, T12, T13

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement interval-specific data structures: `IntervalLabel`, `SharedFrontierState`, and label metadata. Forward labels store current node, arrival/resource/objective functions from source, predecessor path, domain, and extra-expansion flag. Backward labels store current node, functions toward destination, successor path, domain, and extra-expansion flag. SharedFrontierState must store concurrent forward/backward maps and an intersection set.

## Files/packages to create or modify

- `src/main/java/org/uscope/engine/interval/IntervalLabel.java`
- `src/main/java/org/uscope/engine/interval/SharedFrontierState.java`
- `src/test/java/org/uscope/engine/interval/SharedFrontierStateTest.java`

## Acceptance criteria

- Labels can be added and retrieved by node.
- Intersection is detected when both directions reach the same node.
- Metadata includes approximation error and breakpoint counts.
- Concurrent insertion test does not lose labels.

---

# T33: ForwardFrontierSearch for interval queries

**Group:** Interval engine  
**Suggested dependencies:** T10, T11, T12, T19, T32

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement `ForwardFrontierSearch`. Starting at source over the departure interval, recursively expand outgoing edges, compose arrival/resource/objective functions, prevent loops via predecessor history, apply split-function pruning, apply merge-breakpoint compression, and store labels in SharedFrontierState. Terminate when all remaining domain points exceed half budget or lower-bound completion proves infeasibility. Allow one extra edge expansion after half-budget boundary.

## Files/packages to create or modify

- `src/main/java/org/uscope/engine/interval/ForwardFrontierSearch.java`
- `src/test/java/org/uscope/engine/interval/ForwardFrontierSearchTest.java`

## Acceptance criteria

- Forward labels are stored by reached node on toy interval graph.
- Split-function removes infeasible time domains.
- One-extra-edge behavior is covered by a test.
- Lower-bound termination prunes a clearly infeasible branch.

---

# T34: BackwardFrontierSearch for interval queries

**Group:** Interval engine  
**Suggested dependencies:** T10, T11, T12, T19, T32

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement `BackwardFrontierSearch`. Starting at destination over the feasible arrival interval, expand incoming edges in reverse, construct backward path functions toward destination, prevent loops via successor history, apply split/merge optimizations, and store labels in SharedFrontierState. Use lower-bound source-to-node pruning and one extra incoming-edge expansion after the half-budget boundary.

## Files/packages to create or modify

- `src/main/java/org/uscope/engine/interval/BackwardFrontierSearch.java`
- `src/test/java/org/uscope/engine/interval/BackwardFrontierSearchTest.java`

## Acceptance criteria

- Backward labels are stored by reached node on toy interval graph.
- Backward function composition aligns with edge traversal semantics.
- Intersection detection works with forward labels already present.
- Termination and extra-edge behavior are tested.

---

# T35: LabelPairMerger and interval path retrieval

**Group:** Interval engine  
**Suggested dependencies:** T13, T18, T32, T33, T34

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement `LabelPairMerger`. For each intersection node, align every forward label with every backward label. Use forward arrival breakpoints and backward score/resource functions to compute feasible departure times, combined objective vectors, combined resources, and full loopless paths. Validate all constraints and emit CandidatePath objects.

## Files/packages to create or modify

- `src/main/java/org/uscope/engine/interval/LabelPairMerger.java`
- `src/test/java/org/uscope/engine/interval/LabelPairMergerTest.java`

## Acceptance criteria

- Merges a hand-computable forward/backward label pair into the correct path and departure time.
- Rejects temporally incompatible or looped pairs.
- Returns best and/or multiple candidates depending on caller/archive.
- Tracks breakpoint count and approximation error.

---

# T36: IntervalBidirectionalEngine orchestration

**Group:** Interval engine  
**Suggested dependencies:** T24, T32, T33, T34, T35

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement `IntervalBidirectionalEngine`. It must initialize SharedFrontierState, launch forward and backward frontier searches, wait until both finish or deadline expires, then process intersection nodes through LabelPairMerger and add candidates to the archive. Support point interval start=end as a degenerate case where practical.

## Files/packages to create or modify

- `src/main/java/org/uscope/engine/IntervalBidirectionalEngine.java`
- `src/test/java/org/uscope/engine/IntervalBidirectionalEngineTest.java`

## Acceptance criteria

- Engine returns a valid candidate on a toy interval TD graph.
- Finds intersections and merges label pairs.
- Returns best-so-far under deadline.
- Supports BEST and TOP_K output modes.

---

# T37: Parallel runtime and deterministic scheduling

**Group:** Runtime/parallel  
**Suggested dependencies:** T26, T28, T36

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement configurable parallel execution using Java ForkJoinPool or a simple WorkStealingExecutor. Parallelize independent anchor evaluation, pivot evaluation, interval forward/backward searches, and intersection-node merging. Provide deterministic tie-breaking and reproducibility when thread count, seed, and query are fixed.

## Files/packages to create or modify

- `src/main/java/org/uscope/runtime/WorkStealingExecutor.java`
- `src/main/java/org/uscope/runtime/JobPool.java`
- `src/main/java/org/uscope/engine/**/*.java`
- `src/test/java/org/uscope/runtime/ParallelRuntimeTest.java`

## Acceptance criteria

- Thread count is configurable.
- Single-thread and multi-thread runs return the same best result on deterministic toy tests.
- Stats report tasks created, completed, steals, and max queue size.
- Parallel mode improves runtime or best-so-far on a medium synthetic graph.

---

# T38: CLI execution, result writers, and JSON schema

**Group:** CLI/output  
**Suggested dependencies:** T14, T24, T31

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Complete the command-line interface. `Main` must load graph and query files, call UScopeSolver, and write output JSON. Implement `JsonResultWriter` and `CsvResultWriter` with the schema from the implementation plan: status, engine, runtimeMillis, path, departureTime, arrivalTime, utility, objectives, normalizedBenefits, constraints, and stats.

## Files/packages to create or modify

- `src/main/java/org/uscope/Main.java`
- `src/main/java/org/uscope/experiment/JsonResultWriter.java`
- `src/main/java/org/uscope/experiment/CsvResultWriter.java`
- `src/test/java/org/uscope/cli/CliIntegrationTest.java`

## Acceptance criteria

- CLI can run an example static query end-to-end.
- JSON output validates required fields.
- CSV writer emits stable headers.
- Errors return clear status and nonzero exit where appropriate.

---

# T39: Experiment harness and sweep configs

**Group:** Experiments  
**Suggested dependencies:** T38

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Implement `BatchRunner` and `ExperimentConfig`. The harness must run config sweeps over overhead, interval width, number of objectives, number of constraints, constraint tightness, recursion depth, thread count, merge-breakpoint tolerance, and output mode. Each run writes JSON and summary CSV rows with query id, dataset, engine, runtime, utility, raw objectives, constraint slacks, path length, breakpoint count, memory, and status.

## Files/packages to create or modify

- `src/main/java/org/uscope/experiment/BatchRunner.java`
- `src/main/java/org/uscope/experiment/ExperimentConfig.java`
- `configs/experiments/*.json`
- `src/test/java/org/uscope/experiment/BatchRunnerTest.java`

## Acceptance criteria

- BatchRunner executes at least two toy queries and writes summary CSV.
- Sweep parameters expand deterministically.
- Failed queries are recorded without aborting the entire batch unless configured.
- README documents how to run experiments.

---

# T40: Toy datasets and regression test suite

**Group:** Testing  
**Suggested dependencies:** T04-T39 as available

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Create a comprehensive toy dataset and regression suite. Include static, point TD, and interval TD graphs with hand-computable expected answers. Cover function evaluation, graph loading, shortest paths, F/B labeling, feasible edge set, archives, looplessness, multi-constraint validation, multi-objective ranking, split-function, merge-breakpoint, label-pair merging, deadline best-so-far, and deterministic parallel execution.

## Files/packages to create or modify

- `src/test/resources/graphs/*`
- `src/test/resources/queries/*`
- `src/test/java/org/uscope/regression/*.java`

## Acceptance criteria

- Regression tests document expected paths and scores.
- Every bug-prone operation has at least one hand-computable test.
- Tests run quickly under `mvn test`.
- Synthetic data generator, if added, uses a fixed seed.

---

# T41: Documentation, examples, and limitations

**Group:** Documentation  
**Suggested dependencies:** T01-T40 as available

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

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

---

# T42: Performance instrumentation and reproducibility controls

**Group:** Runtime/experiments  
**Suggested dependencies:** T29, T37, T39

## Codex prompt

Common project contract for every task:
- Project name: uscope. Java 21 Maven project. Main package: org.uscope.
- Run `mvn test` before finishing. Keep all existing tests green.
- Add or update JUnit 5 tests for the specific behavior implemented.
- Keep feasibility checking separate from objective ranking. Do not add unsafe CSP-style dominance pruning for constrained maximization.
- Treat static graphs as degenerate time-dependent graphs where useful, and point departures as degenerate intervals where useful.
- Every returned path must be loopless and must satisfy all hard constraints through PathValidator unless a test explicitly constructs an invalid candidate.
- Prefer simple, correct implementations first. Add TODO comments only for performance improvements that do not affect correctness.

Add performance instrumentation and reproducibility controls. Track memory use, expanded labels, generated labels, pruned labels, breakpoint counts, approximation errors, cache hit/miss rates, and wall-clock runtime. Add a global random seed for tie-breaking and score-selection hooks. Ensure result writers include enough metadata to reproduce a run.

## Files/packages to create or modify

- `src/main/java/org/uscope/runtime/SolverStats.java`
- `src/main/java/org/uscope/experiment/*.java`
- `src/test/java/org/uscope/runtime/ReproducibilityTest.java`

## Acceptance criteria

- Two runs with the same seed and one thread produce identical results.
- Stats include memory and breakpoint metrics.
- Experiment CSV includes config hash, seed, engine, thread count, and parameter values.
- Instrumentation has low overhead and can be disabled where appropriate.

---

