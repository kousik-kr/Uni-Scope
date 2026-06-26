package org.uscope.engine.interval;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class SharedFrontierState {
    private final ConcurrentHashMap<Long, List<IntervalLabel>> forward = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, List<IntervalLabel>> backward = new ConcurrentHashMap<>();
    private final Set<Long> intersections = ConcurrentHashMap.newKeySet();

    public void addForward(IntervalLabel label) {
        forward.compute(label.node(), (node, list) -> append(list, label));
        if (backward.containsKey(label.node())) {
            intersections.add(label.node());
        }
    }

    public void addBackward(IntervalLabel label) {
        backward.compute(label.node(), (node, list) -> append(list, label));
        if (forward.containsKey(label.node())) {
            intersections.add(label.node());
        }
    }

    public List<IntervalLabel> forward(long node) {
        return forward.getOrDefault(node, List.of());
    }

    public List<IntervalLabel> backward(long node) {
        return backward.getOrDefault(node, List.of());
    }

    public Set<Long> intersections() {
        return Collections.unmodifiableSet(intersections);
    }

    public int forwardLabelCount() {
        return forward.values().stream().mapToInt(List::size).sum();
    }

    public int backwardLabelCount() {
        return backward.values().stream().mapToInt(List::size).sum();
    }

    private static List<IntervalLabel> append(List<IntervalLabel> list, IntervalLabel label) {
        var copy = list == null ? new ArrayList<IntervalLabel>() : new ArrayList<>(list);
        copy.add(label);
        return Collections.unmodifiableList(copy);
    }
}
