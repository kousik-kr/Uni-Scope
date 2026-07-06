package org.uscope.engine.fusion;

import org.junit.jupiter.api.Test;
import org.uscope.archive.TopKArchive;
import org.uscope.archive.UtilityScorer;
import org.uscope.core.function.ConstantFunction;
import org.uscope.core.graph.Edge;
import org.uscope.core.graph.EdgeAttributes;
import org.uscope.core.graph.Graph;
import org.uscope.core.graph.Node;
import org.uscope.core.metric.MetricDirection;
import org.uscope.core.metric.MetricId;
import org.uscope.core.path.Path;
import org.uscope.core.query.*;
import org.uscope.engine.SolverContext;
import org.uscope.runtime.Deadline;
import org.uscope.runtime.MemoizationCache;
import org.uscope.runtime.SolverStats;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FusionSearchEngineTest {
    @Test
    void returnsBalancedFeasiblePathOnHandBuiltGraph() {
        var graph = new Graph(
                List.of(new Node(1, 0, 0), new Node(2, 1, 0), new Node(3, 2, 0), new Node(4, 3, 0)),
                List.of(
                        edge(1, 1, 2, 1.0, 5.0, 10.0),
                        edge(2, 2, 4, 1.0, 5.0, 10.0),
                        edge(3, 1, 3, 5.0, 8.0, 1.0),
                        edge(4, 3, 4, 5.0, 8.0, 1.0),
                        edge(5, 1, 4, 3.0, 6.0, 3.0)
                )
        );
        var query = new RawQuery(
                "fusion-regression",
                1,
                4,
                DepartureSpec.point(0.0),
                List.of(new ConstraintSpec(MetricId.TRAVEL_TIME, BudgetExpression.ABSOLUTE, 6.0), new ConstraintSpec(MetricId.RISK, BudgetExpression.ABSOLUTE, 5.0)),
                List.of(new ResourceSpec(MetricId.TRAVEL_TIME, 6.0, null), new ResourceSpec(MetricId.RISK, 5.0, null)),
                List.of(new ObjectiveSpec(MetricId.SCORE, MetricDirection.MAX, 1.0, null, 0.0, 20.0)),
                PreferenceModel.weightedSum(),
                OutputMode.best(),
                new QueryPolicy(QueryPolicy.PolicyType.WEIGHTED, ExecutionMode.EXACT_SAFE, 0, 0.0, 0L, 1),
                new SearchParameters("FUSION", 0, 1, 1, 1, 42L, 0L, 0.0, true, ExecutionMode.EXACT_SAFE, 0, 0.0, 0L, 1),
                java.util.Map.of()
        );
        var canonical = new QueryCompiler().compile(graph, query);
        var archive = new TopKArchive(new UtilityScorer(canonical.objectives(), canonical.preference()), 1);
        var context = new SolverContext(Deadline.none(), new SolverStats(), new MemoizationCache(true, new SolverStats()),
                new UtilityScorer(canonical.objectives(), canonical.preference()), new org.uscope.core.path.PathValidator(), new Random(42L));

        new FusionSearchEngine().solve(graph, canonical, archive, context);

        assertFalse(archive.results().isEmpty());
        Path path = archive.results().getFirst().path();
        assertTrue(path.isLoopless());
        assertEquals(List.of(5L), path.edgeIds());
    }

    private static Edge edge(long id, long from, long to, double travelTime, double score, double risk) {
        var attributes = EdgeAttributes.empty()
                .with(MetricId.TRAVEL_TIME, new ConstantFunction(travelTime))
                .with(MetricId.SCORE, new ConstantFunction(score))
                .with(MetricId.RISK, new ConstantFunction(risk));
        return new Edge(id, from, to, attributes);
    }
}