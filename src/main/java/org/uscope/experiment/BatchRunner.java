package org.uscope.experiment;

import org.uscope.core.graph.CsvGraphLoader;
import org.uscope.core.query.RawQuery;
import org.uscope.core.result.CsvResultWriter;
import org.uscope.core.result.JsonResultWriter;
import org.uscope.engine.UScopeSolver;
import org.uscope.runtime.TextFiles;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class BatchRunner {
    public void run(Path configPath) throws IOException {
        var config = ExperimentConfig.fromJson(configPath);
        Files.createDirectories(config.outputDir());
        var graph = new CsvGraphLoader().loadFromManifest(config.graph());
        var solver = new UScopeSolver();
        var summary = config.outputDir().resolve("summary.csv");
        try (var writer = TextFiles.writer(summary)) {
            writer.write("queryId,status,engine,runtimeMillis,routeCount,bestUtility,pathLength,jsonFile");
            writer.newLine();
            for (Path queryPath : config.queries()) {
                try {
                    var query = RawQuery.fromJson(queryPath);
                    var result = solver.solve(graph, query);
                    Path jsonFile = config.outputDir().resolve(query.queryId() + ".json");
                    new JsonResultWriter().write(result, jsonFile);
                    new CsvResultWriter().write(result, config.outputDir().resolve(query.queryId() + ".routes.csv"));
                    double utility = result.routes().isEmpty() ? Double.NaN : result.routes().getFirst().utility();
                    int pathLength = result.routes().isEmpty() ? 0 : result.routes().getFirst().path().edgeCount();
                    writer.write(String.join(",",
                            csv(query.queryId()),
                            csv(result.status().name()),
                            csv(result.engine()),
                            String.valueOf(result.runtimeMillis()),
                            String.valueOf(result.routes().size()),
                            String.valueOf(utility),
                            String.valueOf(pathLength),
                            csv(jsonFile.toString())));
                    writer.newLine();
                } catch (RuntimeException ex) {
                    writer.write(csv(queryPath.toString()) + ",ERROR,,0,0,NaN,0," + csv(ex.getMessage()));
                    writer.newLine();
                    if (config.abortOnFailure()) {
                        throw ex;
                    }
                }
            }
        }
    }

    private static String csv(String value) {
        return "\"" + (value == null ? "" : value).replace("\"", "\"\"") + "\"";
    }
}
