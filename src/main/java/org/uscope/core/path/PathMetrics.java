package org.uscope.core.path;

import org.uscope.core.function.ConstantFunction;
import org.uscope.core.graph.Graph;
import org.uscope.core.metric.MetricId;
import org.uscope.core.metric.ObjectiveVector;
import org.uscope.core.metric.ResourceVector;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class PathMetrics {
    private PathMetrics() {
    }

    public static PathEvaluation evaluate(Graph graph, Path path, double departureTime, Set<MetricId> resources, Set<MetricId> objectives) {
        double clock = departureTime;
        Map<MetricId, Double> resourceValues = new LinkedHashMap<>();
        Map<MetricId, Double> objectiveValues = new LinkedHashMap<>();
        for (MetricId metric : resources) {
            resourceValues.put(metric, 0.0);
        }
        for (MetricId metric : objectives) {
            objectiveValues.put(metric, 0.0);
        }

        for (var edge : path.edges()) {
            var attributes = edge.attributes();
            double travelTime = attributes.getOrDefault(MetricId.TRAVEL_TIME, new ConstantFunction(0.0)).valueAt(clock);
            resourceValues.merge(MetricId.TRAVEL_TIME, travelTime, Double::sum);

            for (MetricId metric : resources) {
                if (metric.equals(MetricId.TRAVEL_TIME)) {
                    continue;
                }
                double value = attributes.value(metric, clock);
                resourceValues.merge(metric, value, Double::sum);
            }
            for (MetricId metric : objectives) {
                double value = attributes.value(metric, clock);
                objectiveValues.merge(metric, value, Double::sum);
            }
            clock += travelTime;
        }
        return new PathEvaluation(departureTime, clock, new ResourceVector(resourceValues), new ObjectiveVector(objectiveValues));
    }
}
