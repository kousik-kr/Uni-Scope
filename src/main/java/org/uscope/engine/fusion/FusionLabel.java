package org.uscope.engine.fusion;

import org.uscope.core.graph.Edge;
import org.uscope.core.metric.ObjectiveVector;
import org.uscope.core.metric.ResourceVector;

import java.util.LinkedHashSet;
import java.util.Set;

public final class FusionLabel {
    private final long vertex;
    private final double arrivalTime;
    private final ResourceVector resources;
    private final ObjectiveVector objectives;
    private final FusionPredecessor predecessor;
    private final Set<Long> visited;
    private final int depth;
    private final boolean stale;

    public FusionLabel(long vertex, double arrivalTime, ResourceVector resources, ObjectiveVector objectives,
                       FusionPredecessor predecessor, Set<Long> visited, int depth, boolean stale) {
        this.vertex = vertex;
        this.arrivalTime = arrivalTime;
        this.resources = resources == null ? ResourceVector.empty() : resources;
        this.objectives = objectives == null ? ObjectiveVector.empty() : objectives;
        this.predecessor = predecessor;
        this.visited = visited == null ? Set.of(vertex) : Set.copyOf(visited);
        this.depth = Math.max(0, depth);
        this.stale = stale;
    }

    public static FusionLabel source(long vertex, double departureTime) {
        var visited = new LinkedHashSet<Long>();
        visited.add(vertex);
        return new FusionLabel(vertex, departureTime, ResourceVector.empty(), ObjectiveVector.empty(), null, visited, 0, false);
    }

    public long vertex() {
        return vertex;
    }

    public double arrivalTime() {
        return arrivalTime;
    }

    public ResourceVector resources() {
        return resources;
    }

    public ObjectiveVector objectives() {
        return objectives;
    }

    public FusionPredecessor predecessor() {
        return predecessor;
    }

    public Set<Long> visited() {
        return visited;
    }

    public int depth() {
        return depth;
    }

    public boolean stale() {
        return stale;
    }

    public FusionLabel extend(Edge edge, double nextArrival, ResourceVector nextResources, ObjectiveVector nextObjectives) {
        var nextVisited = new LinkedHashSet<>(visited);
        nextVisited.add(edge.to());
        return new FusionLabel(edge.to(), nextArrival, nextResources, nextObjectives, new FusionPredecessor(this, edge), nextVisited, depth + 1, false);
    }

    public FusionLabel staleCopy() {
        return new FusionLabel(vertex, arrivalTime, resources, objectives, predecessor, visited, depth, true);
    }
}