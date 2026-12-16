package ru.otus.algo.probability;

import java.util.function.LongConsumer;

final class Traffic {
    static final long[] REQUESTS = {42, 25, 23, 42, 25, 42};

    private Traffic() {}

    static void replay(LongConsumer receiver) {
        for (int round = 0; round < 9; round++) {
            for (long id = 1; id <= 10_000; id++) {
                if (round < 1 + 2 * (id % 5)) receiver.accept(id);
            }
        }
    }

    // SplitMix64. Для каждой строки берем свое начальное смещение.
    static long hash(long id, int row) {
        long z = id + 0x9e3779b97f4a7c15L * (row + 1L);
        z = (z ^ (z >>> 30)) * 0xbf58476d1ce4e5b9L;
        z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
        return z ^ (z >>> 31);
    }

    static int index(long id, int row, int size) {
        return (int) Long.remainderUnsigned(hash(id, row), size);
    }
}
