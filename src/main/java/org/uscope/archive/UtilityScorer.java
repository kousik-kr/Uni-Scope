package org.uscope.archive;

import org.uscope.core.metric.MetricDirection;
import org.uscope.core.metric.MetricId;
import org.uscope.core.metric.ObjectiveVector;
import org.uscope.core.query.ObjectiveSpec;
import org.uscope.core.query.PreferenceModel;

import java.util.Comparator;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class UtilityScorer {
    private final List<ObjectiveSpec> objectives;
    private final PreferenceModel preference;

    public UtilityScorer(List<ObjectiveSpec> objectives, PreferenceModel preference) {
        var copy = new ArrayList<>(objectives == null ? List.<ObjectiveSpec>of() : objectives);
        copy.sort(Comparator.comparingInt(objective ->
                objective.priority() == null ? Integer.MAX_VALUE : objective.priority()));
        this.objectives = List.copyOf(copy);
        this.preference = preference;
    }

    public double score(ObjectiveVector vector) {
        if (preference.type() == PreferenceModel.Type.LEXICOGRAPHIC) {
            return lexicographicScalar(vector);
        }
        if (preference.type() == PreferenceModel.Type.PARETO) {
            return objectives.stream().mapToDouble(o -> normalizedBenefit(o, vector.get(o.metric()))).sum();
        }
        double totalWeight = objectives.stream().mapToDouble(o -> Math.abs(o.weight())).sum();
        if (totalWeight == 0.0) {
            totalWeight = 1.0;
        }
        double utility = 0.0;
        for (var objective : objectives) {
            utility += objective.weight() * normalizedBenefit(objective, vector.get(objective.metric())) / totalWeight;
        }
        return utility;
    }

    public Map<String, Double> normalizedBenefits(ObjectiveVector vector) {
        var map = new LinkedHashMap<String, Double>();
        for (var objective : objectives) {
            map.put(objective.metric().value(), normalizedBenefit(objective, vector.get(objective.metric())));
        }
        return map;
    }

    public Comparator<CandidatePath> comparator() {
        return (a, b) -> {
            if (preference.type() == PreferenceModel.Type.LEXICOGRAPHIC) {
                int lex = compareLexicographic(a.evaluation().objectives(), b.evaluation().objectives());
                if (lex != 0) {
                    return -lex;
                }
            }
            int utility = -Double.compare(a.utility(), b.utility());
            if (utility != 0) {
                return utility;
            }
            int length = Integer.compare(a.path().edgeCount(), b.path().edgeCount());
            if (length != 0) {
                return length;
            }
            return compareEdgeIds(a, b);
        };
    }

    public boolean epsilonDominates(CandidatePath a, CandidatePath b, double epsilon) {
        boolean strictlyBetter = false;
        for (var objective : objectives) {
            double ab = normalizedBenefit(objective, a.evaluation().objectives().get(objective.metric()));
            double bb = normalizedBenefit(objective, b.evaluation().objectives().get(objective.metric()));
            if (ab + epsilon < bb) {
                return false;
            }
            if (ab > bb + epsilon) {
                strictlyBetter = true;
            }
        }
        return strictlyBetter || objectives.isEmpty();
    }

    private double normalizedBenefit(ObjectiveSpec objective, double raw) {
        double min = objective.min() == null ? Math.min(0.0, raw) : objective.min();
        double max = objective.max() == null ? Math.max(1.0, raw) : objective.max();
        if (max == min) {
            return 1.0;
        }
        double benefit = objective.direction() == MetricDirection.MAX
                ? (raw - min) / (max - min)
                : (max - raw) / (max - min);
        if (Double.isNaN(benefit) || Double.isInfinite(benefit)) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0, benefit));
    }

    private int compareLexicographic(ObjectiveVector left, ObjectiveVector right) {
        for (var objective : objectives) {
            MetricId metric = objective.metric();
            int cmp = Double.compare(left.get(metric), right.get(metric));
            if (objective.direction() == MetricDirection.MIN) {
                cmp = -cmp;
            }
            if (cmp != 0) {
                return cmp;
            }
        }
        return 0;
    }

    private double lexicographicScalar(ObjectiveVector vector) {
        double result = 0.0;
        double scale = 1.0;
        for (var objective : objectives) {
            result += normalizedBenefit(objective, vector.get(objective.metric())) * scale;
            scale /= 1000.0;
        }
        return result;
    }

    private static int compareEdgeIds(CandidatePath a, CandidatePath b) {
        var left = a.path().edgeIds();
        var right = b.path().edgeIds();
        int n = Math.min(left.size(), right.size());
        for (int i = 0; i < n; i++) {
            int cmp = Long.compare(left.get(i), right.get(i));
            if (cmp != 0) {
                return cmp;
            }
        }
        return Integer.compare(left.size(), right.size());
    }
}
