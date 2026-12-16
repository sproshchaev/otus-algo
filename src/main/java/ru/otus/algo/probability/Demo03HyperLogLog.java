package ru.otus.algo.probability;

import java.util.Locale;

public final class Demo03HyperLogLog {
    private final int p;
    private final byte[] registers;

    Demo03HyperLogLog(int p) {
        if (p < 4 || p > 18) throw new IllegalArgumentException();
        this.p = p;
        this.registers = new byte[1 << p];
    }

    void add(long id) {
        long hash = Traffic.hash(id, 0);
        int index = (int) (hash >>> (64 - p));
        int rank = Math.min(Long.numberOfLeadingZeros(hash << p) + 1, 65 - p);
        registers[index] = (byte) Math.max(registers[index], rank);
    }

    void merge(Demo03HyperLogLog other) {
        if (p != other.p) throw new IllegalArgumentException();
        for (int i = 0; i < registers.length; i++) {
            registers[i] = (byte) Math.max(registers[i], other.registers[i]);
        }
    }

    double estimate() {
        int m = registers.length;
        double sum = 0;
        int empty = 0;
        for (byte rank : registers) {
            sum += Math.scalb(1.0, -rank);
            if (rank == 0) empty++;
        }
        double alpha = switch (m) {
            case 16 -> 0.673;
            case 32 -> 0.697;
            case 64 -> 0.709;
            default -> 0.7213 / (1 + 1.079 / m);
        };
        double raw = alpha * m * m / sum;
        if (raw <= 2.5 * m && empty > 0) return m * Math.log((double) m / empty);
        return raw;
    }

    public static void main(String[] args) {
        var hll = new Demo03HyperLogLog(4);
        for (long id : Traffic.REQUESTS) {
            long hash = Traffic.hash(id, 0);
            int index = (int) (hash >>> 60);
            hll.add(id);
            String bits = Long.toBinaryString(hash | Long.MIN_VALUE);
            if (hash >= 0) bits = "0" + bits.substring(1);
            System.out.printf(Locale.ROOT, "ID %d  %s | %s...  R[%d] = %d  оценка %.2f%n",
                    id, bits.substring(0, 4), bits.substring(4, 12), index,
                    hll.registers[index], hll.estimate());
        }
    }
}
