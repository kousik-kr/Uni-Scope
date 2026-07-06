package org.uscope.engine.fusion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FusionLabelStore {
    private final Map<Long, List<FusionLabel>> labels = new HashMap<>();

    public List<FusionLabel> labels(long vertex) {
        return labels.getOrDefault(vertex, List.of());
    }

    public void add(FusionLabel label) {
        labels.computeIfAbsent(label.vertex(), ignored -> new ArrayList<>()).add(label);
    }

    public void remove(FusionLabel label) {
        var list = labels.get(label.vertex());
        if (list != null) {
            list.remove(label);
        }
    }
}