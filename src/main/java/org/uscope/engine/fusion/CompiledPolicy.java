package org.uscope.engine.fusion;

import org.uscope.archive.CandidateArchive;
import org.uscope.archive.CandidatePath;
import org.uscope.core.metric.MetricDirection;
import org.uscope.core.query.ObjectiveSpec;
import org.uscope.core.query.QueryPolicy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class CompiledPolicy {
    private final QueryPolicy policy;
    private final List<ObjectiveSpec> objectives;
    private final Comparator<FusionLabel> comparator;

    public CompiledPolicy(QueryPolicy policy, List<ObjectiveSpec> objectives) {
        this.policy = policy;
        var copy = new ArrayList<>(objectives == null ? List.<ObjectiveSpec>of() : objectives);
        copy.sort(Comparator.comparingInt(objective ->
                objective.priority() == null ? Integer.MAX_VALUE : objective.priority()));
        this.objectives = List.copyOf(copy);
        this.comparator = this::compare;
    }

    public int compare(FusionLabel left, FusionLabel right) {
        return switch (policy.type()) {
            case LEXICOGRAPHIC -> compareLexicographic(left, right);
            case TOP_K, WEIGHTED, PARETO -> compareWeighted(left, right);
        };
    }

    public boolean dominatesObjectives(FusionLabel label1, FusionLabel label2) {
        double epsilon = policy.executionMode() == org.uscope.core.query.ExecutionMode.ADAPTIVE_ANYTIME
                ? policy.epsilonDominance()
                : 0.0;
        for (var objective : objectives) {
            double left = oriented(label1.objectives().get(objective.metric()), objective);
            double right = oriented(label2.objectives().get(objective.metric()), objective);
            if (left + epsilon < right) {
                return false;
            }
        }
        return true;
    }

    public String frontierKey(FusionLabel label) {
        return label.vertex() + "@" + label.arrivalTime();
    }

    public boolean updateArchive(CandidateArchive archive, CandidatePath candidate) {
        return archive.tryAdd(candidate);
    }

    public boolean terminationRule(CandidateArchive archive, java.util.Deque<FusionLabel> frontier, ExecutionPlan plan) {
        return frontier.isEmpty();
    }

    public Comparator<FusionLabel> comparator() {
        return comparator;
    }

    public QueryPolicy policy() {
        return policy;
    }

    private int compareWeighted(FusionLabel left, FusionLabel right) {
        double leftScore = 0.0;
        double rightScore = 0.0;
        double weightSum = 0.0;
        for (var objective : objectives) {
            double weight = Math.abs(objective.weight());
            weightSum += weight;
            leftScore += weight * oriented(left.objectives().get(objective.metric()), objective);
            rightScore += weight * oriented(right.objectives().get(objective.metric()), objective);
        }
        if (weightSum == 0.0) {
            weightSum = 1.0;
        }
        int cmp = Double.compare(rightScore / weightSum, leftScore / weightSum);
        if (cmp != 0) {
            return cmp;
        }
        cmp = Double.compare(left.arrivalTime(), right.arrivalTime());
        if (cmp != 0) {
            return cmp;
        }
        return Long.compare(left.vertex(), right.vertex());
    }

    private int compareLexicographic(FusionLabel left, FusionLabel right) {
        for (var objective : objectives) {
            double l = oriented(left.objectives().get(objective.metric()), objective);
            double r = oriented(right.objectives().get(objective.metric()), objective);
            int cmp = Double.compare(r, l);
            if (cmp != 0) {
                return cmp;
            }
        }
        return Double.compare(left.arrivalTime(), right.arrivalTime());
    }

    private double oriented(double value, ObjectiveSpec objective) {
        return objective.direction() == MetricDirection.MAX ? value : -value;
    }
}
