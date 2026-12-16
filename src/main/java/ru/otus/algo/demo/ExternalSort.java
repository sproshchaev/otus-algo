package ru.otus.algo.demo;

import java.io.Closeable;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

final class ExternalSort {
    // Слайд 18. Массив один, длина последнего блока может оказаться меньше.
    static List<Path> split(Path input, Path dir, int chunkSize) throws IOException {
        if (chunkSize <= 0) throw new IllegalArgumentException("Размер блока должен быть положительным");
        long remaining = DemoFiles.count(input);
        long[] block = new long[chunkSize];
        var runs = new ArrayList<Path>();
        try (var in = DemoFiles.reader(input)) {
            while (remaining > 0) {
                int used = (int) Math.min(remaining, block.length);
                for (int i = 0; i < used; i++) block[i] = in.readLong();
                Arrays.sort(block, 0, used);
                Path run = dir.resolve("run-" + runs.size() + ".bin");
                try (var out = DemoFiles.writer(run)) {
                    for (int i = 0; i < used; i++) out.writeLong(block[i]);
                }
                runs.add(run);
                remaining -= used;
            }
        }
        return runs;
    }

    static final class Cursor implements Closeable {
        final int id;
        final DataInputStream in;
        long remaining;
        long value;

        Cursor(int id, Path run) throws IOException {
            this.id = id;
            remaining = DemoFiles.count(run);
            in = DemoFiles.reader(run);
        }

        boolean advance() throws IOException {
            if (remaining == 0) return false;
            value = in.readLong();
            remaining--;
            return true;
        }

        public void close() throws IOException {
            in.close();
        }
    }

    // Слайды 25 и 26. В очереди находится одна голова каждой непустой серии.
    static void merge(List<Path> runs, Path target, boolean trace) throws IOException {
        var q = new PriorityQueue<Cursor>(
                Comparator.comparingLong((Cursor c) -> c.value)
                          .thenComparingInt(c -> c.id));

        try (var inputs = new Inputs(); var out = DemoFiles.writer(target)) {
            for (int i = 0; i < runs.size(); i++) {
                Cursor c = inputs.open(i, runs.get(i));
                if (c.advance()) q.offer(c);
            }
            while (!q.isEmpty()) {
                if (trace) Demo03Merge.showHeads(q);
                Cursor c = q.poll();
                out.writeLong(c.value);
                if (c.advance()) q.offer(c);
                else c.close();
            }
        }
    }

    record Result(Path file, int initialRuns, int levels, long bytesMoved) {}

    static Result sort(Path input, Path dir, int chunkSize, int k) throws IOException {
        if (k < 2) throw new IllegalArgumentException("Нужны хотя бы два входа");
        long start = System.nanoTime();
        List<Path> runs = split(input, dir, chunkSize);
        int initialRuns = runs.size();
        int levels = 0;
        long previous = mark("Создание серий", start, initialRuns);
        if (runs.isEmpty()) {
            return new Result(Files.createFile(dir.resolve("empty.bin")), 0, 0, 0);
        }

        // Слайд 31. На каждом уровне переписываем и последнюю неполную группу.
        while (runs.size() > 1) {
            levels++;
            var next = new ArrayList<Path>();
            for (int i = 0; i < runs.size(); i += k) {
                Path target = dir.resolve("level-" + levels + "-" + next.size() + ".bin");
                merge(runs.subList(i, Math.min(i + k, runs.size())), target, false);
                next.add(target);
            }
            runs = next;
            previous = mark("Слияние " + levels, previous, runs.size());
        }

        long bytes = Files.size(input) * 2 * (levels + 1);
        System.out.printf("Всего %.3f с, проходов %d, чтение и запись %,d МБ%n",
                (previous - start) / 1e9, levels + 1, bytes / 1_000_000);
        return new Result(runs.get(0), initialRuns, levels, bytes);
    }

    private static long mark(String label, long start, int count) {
        long now = System.nanoTime();
        System.out.printf("%s, файлов %d, время %.3f с%n", label, count, (now - start) / 1e9);
        return now;
    }

    // При ошибке открытия или чтения закрываем также все ранее открытые входы.
    private static final class Inputs implements Closeable {
        private final List<Cursor> opened = new ArrayList<>();

        Cursor open(int id, Path run) throws IOException {
            Cursor c = new Cursor(id, run);
            opened.add(c);
            return c;
        }

        public void close() throws IOException {
            IOException error = null;
            for (Cursor c : opened) {
                try {
                    c.close();
                } catch (IOException e) {
                    if (error == null) error = e;
                    else error.addSuppressed(e);
                }
            }
            if (error != null) throw error;
        }
    }
}
