package org.uscope.engine.anchor;

import java.util.ArrayList;
import java.util.List;

public final class PivotEnumerator {
    public List<Double> enumerate(double start, double end, int splits) {
        if (end < start) {
            throw new IllegalArgumentException("Pivot interval end is before start.");
        }
        int n = Math.max(1, splits);
        var pivots = new ArrayList<Double>();
        if (start == end) {
            pivots.add(start);
            return pivots;
        }
        for (int i = 0; i <= n; i++) {
            pivots.add(start + (end - start) * i / n);
        }
        return pivots;
    }
}
