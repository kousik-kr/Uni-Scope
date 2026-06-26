package org.uscope;

import org.uscope.core.graph.CsvGraphLoader;
import org.uscope.core.graph.Graph;
import org.uscope.core.graph.GraphLoadConfig;
import org.uscope.core.query.RawQuery;
import org.uscope.core.result.CsvResultWriter;
import org.uscope.core.result.JsonResultWriter;
import org.uscope.core.result.SolverStatus;
import org.uscope.engine.UScopeSolver;
import org.uscope.experiment.BatchRunner;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) throws Exception {
        Map<String, String> options = parseArgs(args);
        if (options.containsKey("help") || options.isEmpty()) {
            System.out.print(usage());
            return;
        }
        if (options.containsKey("batch")) {
            new BatchRunner().run(Path.of(options.get("batch")));
            return;
        }

        Graph graph = loadGraph(options);
        String queryFile = options.get("query");
        if (queryFile == null) {
            throw new IllegalArgumentException("Missing required --query argument.");
        }
        RawQuery query = RawQuery.fromJson(Path.of(queryFile));
        var result = new UScopeSolver().solve(graph, query);

        String out = options.get("out");
        String format = options.getOrDefault("format", out != null && out.endsWith(".csv") ? "csv" : "json");
        if (out == null || out.equals("-")) {
            System.out.println(new JsonResultWriter().writeString(result));
        } else if (format.equalsIgnoreCase("csv")) {
            new CsvResultWriter().write(result, Path.of(out));
        } else {
            new JsonResultWriter().write(result, Path.of(out));
        }

        if (result.status() == SolverStatus.ERROR) {
            System.exit(2);
        }
    }

    private static Graph loadGraph(Map<String, String> options) throws Exception {
        var loader = new CsvGraphLoader();
        if (options.containsKey("nodes") || options.containsKey("edges")) {
            Path nodes = requiredPath(options, "nodes");
            Path edges = requiredPath(options, "edges");
            Path travel = optionalPath(options, "travel-time-functions");
            Path score = optionalPath(options, "score-functions");
            return loader.load(new GraphLoadConfig(nodes, edges, travel, score));
        }
        String graphPath = options.get("graph");
        if (graphPath == null) {
            throw new IllegalArgumentException("Missing --graph or --nodes/--edges arguments.");
        }
        Path path = Path.of(graphPath);
        if (Files.isDirectory(path)) {
            path = path.resolve("manifest.json");
        }
        return loader.loadFromManifest(path);
    }

    private static Path requiredPath(Map<String, String> options, String key) {
        String value = options.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing required --" + key + " argument.");
        }
        return Path.of(value);
    }

    private static Path optionalPath(Map<String, String> options, String key) {
        String value = options.get(key);
        return value == null || value.isBlank() ? null : Path.of(value);
    }

    private static Map<String, String> parseArgs(String[] args) {
        var options = new LinkedHashMap<String, String>();
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (!arg.startsWith("--")) {
                throw new IllegalArgumentException("Unexpected positional argument: " + arg);
            }
            String key = arg.substring(2);
            if (key.equals("help")) {
                options.put("help", "true");
                continue;
            }
            if (i + 1 >= args.length || args[i + 1].startsWith("--")) {
                options.put(key, "true");
            } else {
                options.put(key, args[++i]);
            }
        }
        return options;
    }

    public static String usage() {
        return """
                U-SCOPE route solver

                Usage:
                  java -jar target/uscope.jar --graph configs/ny_graph.json --query configs/ny_smoke_query.json --out out/result.json
                  java -jar target/uscope.jar --nodes data/ny_td/nodes.csv.gz --edges data/ny_td/edges_static.csv.gz \\
                    --travel-time-functions data/ny_td/travel_time_functions.jsonl.gz \\
                    --score-functions data/ny_td/score_functions.jsonl.gz --query configs/point_td_query.json
                  java -jar target/uscope.jar --batch configs/batch.json

                Options:
                  --help                         Show this message.
                  --graph PATH                   Graph manifest/config JSON or a directory containing manifest.json.
                  --nodes PATH                   Nodes CSV/CSV.GZ with node_id,x,y or id,lat,lon columns.
                  --edges PATH                   Edges CSV/CSV.GZ with arc_id,u,v,distance,base_travel_time.
                  --travel-time-functions PATH   Optional JSONL.GZ piecewise-linear travel-time functions.
                  --score-functions PATH         Optional JSONL.GZ piecewise-constant score intervals.
                  --query PATH                   Query JSON.
                  --out PATH                     Output JSON or CSV path. Use '-' or omit for stdout.
                  --format json|csv              Output format override.
                  --batch PATH                   Run an experiment batch config.

                Core query fields:
                  source, target, departure, constraints, objectives, preference, outputMode, searchParameters.
                """;
    }
}
