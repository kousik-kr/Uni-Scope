package org.uscope.engine;

import org.junit.jupiter.api.Test;
import org.uscope.core.graph.CsvGraphLoader;
import org.uscope.core.query.RawQuery;
import org.uscope.core.result.SolverStatus;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class SolverRegressionTest {
    @Test
    void pointTdSolverReturnsHighScoreDetour() throws Exception {
        var graph = new CsvGraphLoader().loadFromManifest(Path.of("configs/toy_graph.json"));
        var query = RawQuery.fromJson(Path.of("configs/point_td_query.json"));
        var result = new UScopeSolver().solve(graph, query);
        assertEquals(SolverStatus.OK, result.status());
        assertFalse(result.routes().isEmpty());
        assertEquals(java.util.List.of(2L, 3L, 4L), result.routes().getFirst().path().edgeIds());
    }
}
