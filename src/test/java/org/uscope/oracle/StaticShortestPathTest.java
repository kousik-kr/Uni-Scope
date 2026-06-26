package org.uscope.oracle;

import org.junit.jupiter.api.Test;
import org.uscope.core.graph.CsvGraphLoader;
import org.uscope.core.graph.GraphLoadConfig;
import org.uscope.core.metric.MetricId;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StaticShortestPathTest {
    @Test
    void dijkstraFindsExpectedToyPath() throws Exception {
        var graph = new CsvGraphLoader().load(new GraphLoadConfig(
                Path.of("data/toy/nodes.csv"),
                Path.of("data/toy/edges_static.csv"),
                null,
                null
        ));
        var result = new StaticShortestPath().shortestPath(graph, 1, 5, MetricId.TRAVEL_TIME);
        assertTrue(result.found());
        assertEquals(10.0, result.cost(), 1e-9);
        assertEquals(java.util.List.of(0L, 1L), result.path().edgeIds());
    }
}
