package ru.otus.algo.demo;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.PriorityQueue;

public class Demo03Merge {
    public static void main(String[] args) throws Exception {
        try (var work = new DemoFiles.Workspace(DemoFiles.DATA)) {
            var runs = ExternalSort.split(DemoFiles.sample(work.dir), work.dir, 4);
            Path result = work.dir.resolve("sorted.bin");
            System.out.println("   A   B   C     Выбор");
            ExternalSort.merge(runs, result, true);

            long[] actual = DemoFiles.smallFile(result);
            System.out.println("Итог " + Arrays.toString(actual));
            long[] expected = {-3, 0, 1, 2, 4, 4, 6, 7, 8, 9};
            if (!Arrays.equals(actual, expected)) throw new AssertionError("Результаты различаются");
        }
    }

    static void showHeads(PriorityQueue<ExternalSort.Cursor> q) {
        String[] heads = {"-", "-", "-"};
        for (var c : q) heads[c.id] = Long.toString(c.value);
        var first = q.element();
        System.out.printf("%4s%4s%4s     %2d из %c%n",
                heads[0], heads[1], heads[2], first.value, 'A' + first.id);
    }
}
