package ru.otus.algo.probability;

import java.util.Arrays;
import java.util.BitSet;

public final class Demo01Bloom {
    private final int size;
    private final int hashes;
    private final BitSet bits;

    Demo01Bloom(int size, int hashes) {
        if (size < 1 || hashes < 1) throw new IllegalArgumentException();
        this.size = size;
        this.hashes = hashes;
        this.bits = new BitSet(size);
    }

    void add(long id) {
        for (int i = 0; i < hashes; i++) bits.set(Traffic.index(id, i, size));
    }

    boolean mightContain(long id) {
        for (int i = 0; i < hashes; i++) {
            int index = Traffic.index(id, i, size);
            if (!bits.get(index)) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        var filter = new Demo01Bloom(8, 2);
        for (long id : Traffic.REQUESTS) {
            filter.add(id);
            System.out.printf("ID %d  позиции %d и %d  единицы %s%n",
                    id, Traffic.index(id, 0, 8), Traffic.index(id, 1, 8), filter.bits);
        }
        for (long id : new long[]{42, 32, 38}) {
            boolean seen = Arrays.stream(Traffic.REQUESTS).anyMatch(x -> x == id);
            System.out.printf("ID %d  позиции %d и %d  Bloom %b  точно %b%n",
                    id, Traffic.index(id, 0, 8), Traffic.index(id, 1, 8),
                    filter.mightContain(id), seen);
        }
    }
}
