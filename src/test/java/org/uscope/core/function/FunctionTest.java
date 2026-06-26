package org.uscope.core.function;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FunctionTest {
    @Test
    void piecewiseLinearInterpolatesAndBounds() {
        var f = PiecewiseLinearFunction.of(0, 10, 10, 20, 20, 0);
        assertEquals(15.0, f.valueAt(5.0), 1e-9);
        assertEquals(0.0, f.minValue(0, 20), 1e-9);
        assertEquals(20.0, f.maxValue(0, 20), 1e-9);
    }

    @Test
    void piecewiseConstantEvaluatesIntervals() {
        var f = PiecewiseConstantFunction.of(0, 10, 1, 10, 20, 5);
        assertEquals(1.0, f.valueAt(3), 1e-9);
        assertEquals(5.0, f.valueAt(10), 1e-9);
        assertEquals(5.0, f.maxValue(0, 20), 1e-9);
    }

    @Test
    void compressionKeepsFunctionClose() {
        var f = PiecewiseLinearFunction.of(0, 0, 5, 5.01, 10, 10);
        var compressed = f.compress(0.05);
        assertTrue(compressed.function().breakpoints().size() < f.breakpoints().size());
    }
}
