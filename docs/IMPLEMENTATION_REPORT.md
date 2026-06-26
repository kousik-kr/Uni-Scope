# Implementation Report

This generated project implements the U-SCOPE subtask contract as a single cohesive Java 21 repository.

## Implemented foundations

- Maven `pom.xml` with Java 21, JUnit 5, Jackson dependencies, and executable shade jar config.
- CLI with `--help`, `--graph`, `--nodes`, `--edges`, `--travel-time-functions`, `--score-functions`, `--query`, `--out`, `--format`, and `--batch`.
- Full package tree requested by the subtasks.

## Implemented core modules

- Metric identifiers, directions, types, scalar/vector wrappers.
- Immutable graph primitives and adjacency API.
- Static CSV and gzip CSV graph loading.
- Time-dependent JSONL/gzip JSONL travel-time and score loading.
- Constant, piecewise-linear, and piecewise-constant time functions.
- Function operations: restrict, sample, add, bounds, arrival composition, latest-departure approximation, compression metadata.
- Path representation, builder, metrics, and validation.

## Implemented query/result/archive modules

- Raw query parser.
- Canonical query compiler with budget expression resolution.
- Weighted-sum, lexicographic, and Pareto scoring helpers.
- Best, Top-K, and epsilon-Pareto archives.
- JSON-friendly route and solver result models.
- JSON and CSV result writers.

## Implemented oracle modules

- Lower-bound graph.
- Static Dijkstra shortest path.
- Point time-dependent forward earliest-arrival labeling.
- Point time-dependent backward latest-departure labeling.
- Point/static/interval feasible region helpers.

## Implemented engines

- Min-cost baseline.
- Static recursive anchor engine.
- Point time-dependent edge-pivot engine.
- Interval bidirectional orchestration with interval frontier data structures and label-pair merger.

## Implemented runtime/experiment modules

- Deadlines.
- Memoization cache.
- Solver statistics and reproducibility metadata.
- Deterministic executor wrapper.
- Batch experiment runner and config parser.

## Validation policy

Search engines generate candidates, but `PathValidator` validates final paths before archive insertion. Objective ranking is handled only by archives/scorers.

## Known engineering limits

- Interval search uses sampled departures and small-graph frontier merging rather than a fully optimized exact interval solver.
- Parallel hooks are present, but most default example runs are single-thread deterministic.
- Maven was not available in the generation environment, so main sources were compiled with `javac --release 21` and a runnable jar was produced with the JDK `jar` tool.
