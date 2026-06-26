package org.uscope.experiment;

import org.uscope.runtime.SimpleJson;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public record ExperimentConfig(Path graph, List<Path> queries, Path outputDir, boolean abortOnFailure) {
    public static ExperimentConfig fromJson(Path path) throws IOException {
        var map = SimpleJson.parseObject(path);
        Path base = path.getParent() == null ? Path.of(".") : path.getParent();
        Path graph = base.resolve(SimpleJson.string(map, "graph", "configs/ny_graph.json")).normalize();
        Path output = base.resolve(SimpleJson.string(map, "outputDir", "out/experiment")).normalize();
        boolean abort = SimpleJson.booleanValue(map, "abortOnFailure", false);
        Object rawQueries = map.get("queries");
        if (!(rawQueries instanceof List<?> list) || list.isEmpty()) {
            throw new IllegalArgumentException("Experiment config must include a non-empty queries array.");
        }
        var queries = list.stream()
                .map(Object::toString)
                .map(base::resolve)
                .map(Path::normalize)
                .toList();
        return new ExperimentConfig(graph, queries, output, abort);
    }

    public Map<String, Object> asMap() {
        return Map.of("graph", graph.toString(), "queries", queries.stream().map(Path::toString).toList(),
                "outputDir", outputDir.toString(), "abortOnFailure", abortOnFailure);
    }
}
