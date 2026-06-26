package org.uscope.core.graph;

import org.junit.jupiter.api.Test;
import org.uscope.core.metric.MetricId;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvGraphLoaderTest {
    @Test
    void loadsStaticAndTimeDependentToyGraph() throws Exception {
        var graph = new CsvGraphLoader().load(new GraphLoadConfig(
                Path.of("data/toy/nodes.csv"),
                Path.of("data/toy/edges_static.csv"),
                Path.of("data/toy/travel_time_functions.jsonl"),
                Path.of("data/toy/score_functions.jsonl")
        ));
        assertEquals(5, graph.nodeCount());
        assertEquals(7, graph.edgeCount());
        assertEquals(2, graph.outgoing(1).size());
        assertTrue(graph.edge(3).attributes().get(MetricId.SCORE).isPresent());
        assertEquals(10.0, graph.edge(3).attributes().value(MetricId.SCORE, 0), 1e-9);
    }
}
