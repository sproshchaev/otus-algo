package ru.otus.algo.probability;

import java.util.Arrays;

public final class Demo02CountMin {
    private final int[][] counts;
    private final int width;

    Demo02CountMin(int depth, int width) {
        if (depth < 1 || width < 1) throw new IllegalArgumentException();
        this.width = width;
        this.counts = new int[depth][width];
    }

    void add(long id) {
        for (int row = 0; row < counts.length; row++) {
            int col = Traffic.index(id, row, width);
            counts[row][col] = Math.incrementExact(counts[row][col]);
        }
    }

    int estimate(long id) {
        int min = Integer.MAX_VALUE;
        for (int row = 0; row < counts.length; row++) {
            int col = Traffic.index(id, row, width);
            min = Math.min(min, counts[row][col]);
        }
        return min;
    }

    public static void main(String[] args) {
        long exact = Arrays.stream(Traffic.REQUESTS).filter(id -> id == 42).count();
        for (int width : new int[]{4, 8}) {
            var sketch = new Demo02CountMin(2, width);
            for (long id : Traffic.REQUESTS) sketch.add(id);
            for (int row = 0; row < 2; row++) {
                int col = Traffic.index(42, row, width);
                System.out.printf("%s  ID 42  столбец %d  значение %d%n",
                        Arrays.toString(sketch.counts[row]), col, sketch.counts[row][col]);
            }
            System.out.printf("Ширина %d  минимум %d  точно %d%n", width, sketch.estimate(42), exact);
        }
    }
}
