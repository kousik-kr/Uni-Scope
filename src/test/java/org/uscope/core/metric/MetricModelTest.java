package org.uscope.core.metric;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MetricModelTest {
    @Test
    void builtInAndCustomIdsWorkInMaps() {
        var map = Map.of(MetricId.TRAVEL_TIME, 10.0, MetricId.of("custom_reward"), 2.0);
        assertEquals(10.0, map.get(MetricId.of("base_travel_time")));
        assertEquals(2.0, map.get(MetricId.of("CUSTOM-REWARD")));
    }

    @Test
    void vectorsAddAndSerialize() {
        var left = ResourceVector.of(MetricId.DISTANCE, 5.0);
        var right = ResourceVector.of(MetricId.DISTANCE, 7.0).with(MetricId.RISK, 2.0);
        var sum = left.add(right);
        assertEquals(12.0, sum.get(MetricId.DISTANCE));
        assertTrue(sum.asStringMap().containsKey("risk"));
    }

    @Test
    void directionParsingSupportsAliases() {
        assertEquals(MetricDirection.MIN, MetricDirection.parse("lower_is_better"));
        assertEquals(MetricDirection.MAX, MetricDirection.parse("maximize"));
    }
}
