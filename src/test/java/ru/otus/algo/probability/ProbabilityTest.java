package ru.otus.algo.probability;

import java.util.HashMap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProbabilityTest {
    @Test
    void bloomAnswersForUnseenKeysDiffer() {
        var filter = new Demo01Bloom(8, 2);
        assertFalse(filter.mightContain(42));
        for (long id : Traffic.REQUESTS) filter.add(id);
        for (long id : Traffic.REQUESTS) assertTrue(filter.mightContain(id));
        assertFalse(filter.mightContain(32));
        assertTrue(filter.mightContain(38));
    }

    @Test
    void widerRowsRemoveTheTwoCollisionsInTheExample() {
        var small = new Demo02CountMin(2, 4);
        var large = new Demo02CountMin(2, 8);
        assertEquals(0, small.estimate(42));
        for (long id : Traffic.REQUESTS) {
            small.add(id);
            large.add(id);
        }
        assertEquals(4, small.estimate(42));
        assertEquals(3, large.estimate(42));
    }

    @Test
    void hllHandlesEmptyAndRepeatedIds() {
        var hll = new Demo03HyperLogLog(4);
        assertEquals(0.0, hll.estimate());
        for (long id : Traffic.REQUESTS) hll.add(id);
        assertEquals(16 * Math.log(16.0 / 13), hll.estimate(), 1e-9);
        double before = hll.estimate();
        hll.add(42);
        assertEquals(before, hll.estimate());
        assertThrows(IllegalArgumentException.class, () -> hll.merge(new Demo03HyperLogLog(8)));
    }

    @Test
    void estimatesAgreeWithSlidesAndRespectOneSidedErrors() {
        var truth = new HashMap<Long, Integer>();
        Traffic.replay(id -> truth.merge(id, 1, Integer::sum));
        assertEquals(50_000, truth.values().stream().mapToInt(Integer::intValue).sum());
        assertEquals(10_000, truth.size());
        assertEquals(5, truth.get(42L));
        for (int width : new int[]{1024, 8192}) {
            var cms = new Demo02CountMin(4, width);
            Traffic.replay(cms::add);
            truth.forEach((id, count) -> assertTrue(cms.estimate(id) >= count));
            assertEquals(width == 1024 ? 33 : 5, cms.estimate(42));
            assertEquals(width == 1024 ? 9997 : 2491, truth.entrySet().stream()
                    .filter(e -> cms.estimate(e.getKey()) > e.getValue()).count());
        }
        for (int bits : new int[]{48_000, 96_000}) {
            var filter = new Demo01Bloom(bits, 7);
            Traffic.replay(filter::add);
            truth.keySet().forEach(id -> assertTrue(filter.mightContain(id)));
            int falsePositives = 0;
            for (int id = 10_001; id <= 20_000; id++) {
                assertFalse(truth.containsKey((long) id));
                if (filter.mightContain(id)) falsePositives++;
            }
            assertEquals(bits == 48_000 ? 1552 : 82, falsePositives);
        }
    }

    @Test
    void overlappingPartitionsGiveTheSameEstimateAsAFullPass() {
        for (int p : new int[]{8, 12}) {
            var left = new Demo03HyperLogLog(p);
            var right = new Demo03HyperLogLog(p);
            var all = new Demo03HyperLogLog(p);
            for (int id = 1; id <= 10_000; id++) {
                if (id <= 6000) left.add(id);
                if (id > 4000) right.add(id);
                all.add(id);
            }
            left.merge(right);
            assertEquals(all.estimate(), left.estimate());
            assertEquals(p == 8 ? 9421.04 : 10098.95, all.estimate(), 0.005);
        }
    }
}
