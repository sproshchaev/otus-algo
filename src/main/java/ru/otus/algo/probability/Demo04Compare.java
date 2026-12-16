package ru.otus.algo.probability;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class Demo04Compare {
    private Demo04Compare() {}

    public static void main(String[] args) {
        Map<Long, Integer> exact = new HashMap<>();
        Traffic.replay(id -> exact.merge(id, 1, Integer::sum));
        int events = exact.values().stream().mapToInt(Integer::intValue).sum();
        System.out.printf("Запросов %d  разных ID %d  у ID 42 запросов %d%n",
                events, exact.size(), exact.get(42L));

        for (int bits : new int[]{48_000, 96_000}) {
            var bloom = new Demo01Bloom(bits, 7);
            Traffic.replay(bloom::add);
            int falsePositives = 0;
            for (long id = 10_001; id <= 20_000; id++) {
                if (bloom.mightContain(id)) falsePositives++;
            }
            System.out.printf(Locale.ROOT, "Bloom %d бит  ложных %d из 10000 (%.2f%%)%n",
                    bits, falsePositives, falsePositives / 100.0);
        }

        for (int width : new int[]{1024, 8192}) {
            var cms = new Demo02CountMin(4, width);
            Traffic.replay(cms::add);
            long above = exact.entrySet().stream()
                    .filter(entry -> cms.estimate(entry.getKey()) > entry.getValue()).count();
            System.out.printf("CMS 4 x %d  ID 42 оценка %d  завышено у %d ID%n",
                    width, cms.estimate(42), above);
        }

        for (int p : new int[]{8, 12}) {
            var hll = new Demo03HyperLogLog(p);
            var left = new Demo03HyperLogLog(p);
            var right = new Demo03HyperLogLog(p);
            Traffic.replay(id -> {
                hll.add(id);
                if (id <= 6000) left.add(id);
                if (id > 4000) right.add(id);
            });
            left.merge(right);
            double estimate = hll.estimate();
            System.out.printf(Locale.ROOT,
                    "HLL %d регистров  оценка %.2f  ошибка %+.2f%%  объединение %.2f%n",
                    1 << p, estimate, 100 * (estimate / exact.size() - 1), left.estimate());
        }
    }
}
