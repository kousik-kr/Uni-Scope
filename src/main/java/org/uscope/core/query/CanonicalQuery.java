package org.uscope.core.query;

import org.uscope.core.metric.MetricId;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public record CanonicalQuery(
        String queryId,
        long source,
        long target,
        double departureStart,
        double departureEnd,
        MetricId primaryResource,
        List<CanonicalConstraint> constraints,
        List<ResourceSpec> resources,
        List<ObjectiveSpec> objectives,
        PreferenceModel preference,
        OutputMode outputMode,
        QueryPolicy policy,
        SearchParameters searchParameters,
        boolean intervalFieldsPresent,
        boolean ignoreIntervalFieldsForFusion
) {
    public CanonicalQuery {
        constraints = List.copyOf(constraints == null ? List.of() : constraints);
        resources = List.copyOf(resources == null ? List.of() : resources);
        objectives = List.copyOf(objectives == null ? List.of() : objectives);
        if (primaryResource == null) {
            primaryResource = MetricId.TRAVEL_TIME;
        }
        if (policy == null) {
            policy = QueryPolicy.defaults();
        }
    }

    public boolean isPointDeparture() {
        return departureStart == departureEnd;
    }

    public double primaryBudget() {
        return constraints.stream()
                .filter(c -> c.metric().equals(primaryResource))
                .mapToDouble(CanonicalConstraint::upperBound)
                .findFirst()
                .orElse(Double.POSITIVE_INFINITY);
    }

    public Set<MetricId> resourceMetrics() {
        var set = constraints.stream().map(CanonicalConstraint::metric).collect(Collectors.toCollection(java.util.LinkedHashSet::new));
        set.addAll(resources.stream().map(ResourceSpec::metric).collect(Collectors.toCollection(java.util.LinkedHashSet::new)));
        set.add(MetricId.TRAVEL_TIME);
        return set;
    }

    public Set<MetricId> objectiveMetrics() {
        return objectives.stream().map(ObjectiveSpec::metric).collect(Collectors.toCollection(java.util.LinkedHashSet::new));
    }

    public CanonicalQuery withPointDeparture(double departureTime) {
        return new CanonicalQuery(queryId, source, target, departureTime, departureTime, primaryResource,
                constraints, resources, objectives, preference, outputMode, policy, searchParameters,
                intervalFieldsPresent, ignoreIntervalFieldsForFusion);
    }

    public CanonicalQuery withSourceTarget(long newSource, long newTarget, double newDeparture, double primaryBudget) {
        var newConstraints = constraints.stream()
                .map(c -> c.metric().equals(primaryResource) ? new CanonicalConstraint(c.metric(), primaryBudget, c.sourceSpec()) : c)
                .toList();
        return new CanonicalQuery(queryId, newSource, newTarget, newDeparture, newDeparture, primaryResource,
                newConstraints, resources, objectives, preference, outputMode, policy, searchParameters,
                intervalFieldsPresent, ignoreIntervalFieldsForFusion);
    }

    public Map<String, Object> asMap() {
        var map = new LinkedHashMap<String, Object>();
        map.put("queryId", queryId);
        map.put("source", source);
        map.put("target", target);
        map.put("departureStart", departureStart);
        map.put("departureEnd", departureEnd);
        map.put("primaryResource", primaryResource.value());
        map.put("constraints", constraints.stream().map(CanonicalConstraint::asMap).toList());
        map.put("resources", resources.stream().map(ResourceSpec::asMap).toList());
        map.put("objectives", objectives.stream().map(ObjectiveSpec::asMap).toList());
        map.put("preference", preference.type().name());
        map.put("outputMode", outputMode.type().name());
        map.put("policy", policy.asMap());
        map.put("searchParameters", searchParameters.asMap());
        map.put("intervalFieldsPresent", intervalFieldsPresent);
        map.put("ignoreIntervalFieldsForFusion", ignoreIntervalFieldsForFusion);
        return map;
    }
}
