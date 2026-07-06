# U-SCOPE Java Route Solver

`uscope` is a Java 21 Maven project for heuristic constrained route search on static and time-dependent directed graphs. It follows the attached U-SCOPE subtask breakdown and keeps hard feasibility validation separate from objective ranking.

The repository includes:

- Static and time-dependent graph loaders for the uploaded `nodes.csv.gz`, `edges_static.csv.gz`, `travel_time_functions.jsonl.gz`, and `score_functions.jsonl.gz` files.
- Core metric, graph, path, query, function, archive, oracle, engine, runtime, and experiment packages under `org.uscope`.
- Baseline min-cost search, static recursive anchor search, point time-dependent edge-pivot search, and interval bidirectional orchestration.
- Fixed-departure FUSION search for generalized TD-CPO queries with policy-driven archives.
- BEST, TOP_K, weighted-sum, lexicographic, and epsilon-Pareto output support.
- JSON and CSV result writers, batch experiment runner, regression tests, and runnable examples.

## Build

```bash
mvn test
mvn package
java -jar target/uscope.jar --help
```

A precompiled `target/uscope.jar` is also included in this generated project for environments that have Java 21 but do not have Maven installed.

## Quick run on the toy graph

```bash
java -jar target/uscope.jar \
  --graph configs/toy_graph.json \
  --query configs/point_td_query.json \
  --out out/point_result.json
```

Print the result to stdout:

```bash
java -jar target/uscope.jar \
  --graph configs/toy_graph.json \
  --query configs/static_query.json \
  --out -
```

Run the batch harness:

```bash
java -jar target/uscope.jar --batch configs/batch.json
```

## Run with the uploaded NY time-dependent graph

The uploaded graph files are packaged under `data/ny_td/`.

```bash
java -jar target/uscope.jar \
  --graph configs/ny_graph.json \
  --query configs/ny_smoke_query.json \
  --out out/ny_result.json
```

For NY-scale experiments, create a query whose `source` and `target` are connected node ids from the NY road graph. The included `ny_smoke_query.json` uses node `1 -> 2` from the uploaded data as a loader/runtime smoke test; create larger connected source/target queries for experiments.

## Graph formats

### Static nodes

`nodes.csv` or `nodes.csv.gz`:

```csv
node_id,x,y
1,-73530767,41085396
```

Aliases accepted:

- Node id: `node_id`, `id`
- Coordinates: `x,y`, `lon,lat`, `longitude,latitude`

### Static edges

`edges_static.csv` or `edges_static.csv.gz`:

```csv
arc_id,u,v,distance,base_travel_time
0,1,2,803,2008
```

Aliases accepted:

- Edge id: `arc_id`, `edge_id`, `id`
- Endpoints: `u,v`, `from,to`, `source,target`
- `base_travel_time` is normalized to metric id `travel_time`.

Any additional metric column is loaded as a static `ConstantFunction`, for example `risk`, `toll`, `energy`, `score`, or custom metric ids.

### Time-dependent travel time JSONL

```json
{"arc_id":0,"travel_time_breakpoints":[[0,2008.0],[420,2008.0],[600,2100.0],[1440,2008.0]]}
```

Each line overrides or adds a piecewise-linear `travel_time` function for one edge.

### Time-dependent score JSONL

```json
{"arc_id":0,"score_intervals":[[0,420,0],[420,480,8],[480,540,2],[540,600,1]]}
```

Each line overrides or adds a piecewise-constant `score` function. Unlisted edges have score zero.

### Manifest/config JSON

```json
{
  "nodes": "../data/ny_td/nodes.csv.gz",
  "edges": "../data/ny_td/edges_static.csv.gz",
  "travelTimeFunctions": "../data/ny_td/travel_time_functions.jsonl.gz",
  "scoreFunctions": "../data/ny_td/score_functions.jsonl.gz"
}
```

The loader also understands the generated `manifest.json` shape in `data/ny_td/`.

## Query JSON

Point time-dependent query:

```json
{
  "queryId": "toy-point-td",
  "source": 1,
  "target": 5,
  "departure": {"type": "POINT", "time": 0},
  "constraints": [
    {"metric": "travel_time", "expression": "ABSOLUTE", "value": 15}
  ],
  "objectives": [
    {"metric": "score", "direction": "MAX", "weight": 1.0, "min": 0, "max": 20}
  ],
  "preference": {"type": "WEIGHTED_SUM"},
  "outputMode": {"type": "BEST"},
  "searchParameters": {
    "engine": "POINT_TD",
    "recursionDepth": 1,
    "maxAnchors": 20,
    "seed": 42
  }
}
```

Supported departure types:

- `STATIC`
- `POINT`
- `INTERVAL`

Supported budget expressions:

- `ABSOLUTE`
- `FASTEST_PLUS_PERCENT`
- `FASTEST_PLUS_ABSOLUTE`
- `SHORTEST_MULTIPLIER`

Supported preference/output modes:

- `WEIGHTED_SUM` with `BEST` or `TOP_K`
- `LEXICOGRAPHIC`
- `PARETO` with `EPSILON_PARETO`

### FUSION fixed-departure queries

FUSION is selected explicitly with `searchParameters.engine: "FUSION"` or implicitly when a query is marked for fixed-departure generalized TD-CPO execution. It uses the same canonical query shape as the legacy engines, but it only accepts a fixed departure time in the FUSION path.

Recommended FUSION policy fields:

```json
{
  "policy": {
    "type": "WEIGHTED",
    "executionMode": "EXACT_SAFE",
    "labelCap": 0,
    "epsilonDominance": 0.0,
    "timeLimitMillis": 0,
    "topK": 1
  },
  "resources": [
    {"metric": "travel_time", "upperBound": 15},
    {"metric": "risk", "upperBound": 5}
  ],
  "objectives": [
    {"metric": "score", "direction": "MAX", "weight": 1.0, "priority": 0}
  ]
}
```

Supported FUSION policy types:

- `WEIGHTED`
- `LEXICOGRAPHIC`
- `TOP_K`
- `PARETO`

Execution modes:

- `EXACT_SAFE` disables unsafe truncation and inadmissible pruning.
- `ADAPTIVE_ANYTIME` may use heuristic ordering and time limits, but still returns only feasible paths.

FUSION differs from the legacy interval/profile engines in two ways: it does not model interval/profile departures on its fixed-departure path, and it prunes labels with arrival-time-aware dominance instead of the older CSP-style static dominance rules.

## Output schema

JSON output includes:

- `status`
- `message`
- `engine`
- `runtimeMillis`
- canonical `query`
- `routes`
- `stats`

Each route includes:

- `path.edgeIds`
- `path.nodeIds`
- `departureTime`
- `arrivalTime`
- `travelTime`
- additive `resources`
- raw `objectives`
- `utility`
- `normalizedBenefits`
- per-constraint slack records

CSV output emits stable headers for summaries and route lists.

## Engines

### `MIN_COST_BASELINE`

Computes the fastest/min-cost path under the primary resource and validates all hard constraints.

### `STATIC_RECURSIVE`

A Spatial-RG style anchor heuristic. It ranks objective-positive anchor edges, composes shortest subpaths through anchors, enforces looplessness, and validates candidates before archive insertion.

### `POINT_TD_EDGE_PIVOT`

A PC-Max style point time-dependent heuristic. It builds a feasible region with forward/backward labels, evaluates feasible objective-positive anchor edges, composes left/anchor/right paths, and validates candidates.

### `INTERVAL_BIDIRECTIONAL`

Interval orchestration that samples the departure interval and runs point TD search for best-so-far candidates. On small graphs it also builds forward/backward interval frontiers, detects intersections, and merges label pairs.

### `FUSION`

Policy-driven fixed-departure generalized TD-CPO search. It uses a label frontier, resource lower bounds, arrival-time-aware dominance, and archive policies for best, top-k, and Pareto output.

## Validation model

Every final candidate is checked by `PathValidator` for:

- Source and target match
- Looplessness
- Hard resource constraints
- No explicit waiting
- Valid metric/resource propagation

Objective directions are used only by the archive/ranking layer. The engines do not prune candidates just because an objective direction looks unfavorable.

## Performance and reproducibility

Runtime stats include:

- Nodes expanded
- Feasible nodes and edges
- Anchors evaluated
- Candidates generated/accepted/rejected
- Forward/backward labels
- Cache hits/misses
- Runtime and memory
- Seed and thread count

Use fixed `seed` and `threadCount: 1` for deterministic regression runs.

## Limitations

This is a correct-by-validation heuristic framework, not an exact solver for every U-SCOPE variant. Interval search uses approximation and sampled departure times for large graphs. Merge-breakpoint compression is implemented for piecewise-linear functions but should be tuned per dataset. Large NY-scale runs can consume significant memory if `maxAnchors`, recursion depth, or output frontier sizes are set too high. Waiting is not modeled by default.

FUSION is currently implemented as a separate fixed-departure layer. Legacy SCOPE, PC-Max, iSCOPE, BiSCOPE, PACE, interval, and profile-query engines are preserved and still selectable through their existing engine names.
