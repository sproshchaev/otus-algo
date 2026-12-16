package ru.otus.algo.demo;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.SplittableRandom;

import static java.nio.file.StandardOpenOption.CREATE_NEW;

final class DemoFiles {
    static final Path DATA = Path.of("data");
    static final Path INPUT = DATA.resolve("billion.bin");
    static final Path OUTPUT = DATA.resolve("sorted.bin");
    static final int BILLION = 1_000_000_000;
    static final int BUFFER = 512 * 1024;

    static DataInputStream reader(Path file) throws IOException {
        return new DataInputStream(new BufferedInputStream(Files.newInputStream(file), BUFFER));
    }

    static DataOutputStream writer(Path file) throws IOException {
        return new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(file, CREATE_NEW), BUFFER));
    }

    static long count(Path file) throws IOException {
        long bytes = Files.size(file);
        if (bytes % Long.BYTES != 0) {
            throw new IOException("Неполное число в конце файла " + file);
        }
        return bytes / Long.BYTES;
    }

    static void generate(Path file, int count) throws IOException {
        var random = new SplittableRandom(42);
        try (var out = writer(file)) {
            for (int i = 0; i < count; i++) {
                out.writeLong(random.nextLong());
            }
        }
    }

    static Path sample(Path dir) throws IOException {
        Path file = dir.resolve("ten.bin");
        try (var out = writer(file)) {
            for (long value : new long[]{9, 1, 4, 7, 8, 2, 4, 0, 6, -3}) {
                out.writeLong(value);
            }
        }
        return file;
    }

    static long[] smallFile(Path file) throws IOException {
        if (count(file) > 100) throw new IOException("Для вывода целиком подходят только короткие файлы");
        long[] numbers = new long[(int) count(file)];
        try (var in = reader(file)) {
            for (int i = 0; i < numbers.length; i++) numbers[i] = in.readLong();
        }
        return numbers;
    }

    record Totals(long count, long sum, long xor) {}

    static Totals inspect(Path file, boolean checkOrder) throws IOException {
        long size = count(file);
        long previous = Long.MIN_VALUE;
        long sum = 0;
        long xor = 0;
        try (var in = reader(file)) {
            for (long i = 0; i < size; i++) {
                long current = in.readLong();
                if (checkOrder && current < previous) {
                    throw new IOException("Порядок нарушен, позиция " + i + ", " + previous + " > " + current);
                }
                previous = current;
                sum += current;
                xor ^= current;
            }
        }
        return new Totals(size, sum, xor);
    }

    static void verify(Totals expected, Path result) throws IOException {
        Totals actual = inspect(result, true);
        if (!actual.equals(expected)) throw new IOException("Ожидали " + expected + ", получили " + actual);
        System.out.printf("Проверено %,d чисел. Порядок, количество, сумма и XOR в норме.%n", actual.count());
    }

    static void requireSpace(long bytes) throws IOException {
        Files.createDirectories(DATA);
        if (Files.getFileStore(DATA).getUsableSpace() < bytes) {
            throw new IOException("Требуется не менее " + bytes / 1_000_000_000 + " ГБ свободного места.");
        }
    }

    // Удаляем только содержимое собственного временного каталога.
    static final class Workspace implements AutoCloseable {
        final Path dir;

        Workspace(Path parent) throws IOException {
            dir = Files.createTempDirectory(Files.createDirectories(parent), "runs-");
        }

        public void close() throws IOException {
            try (var files = Files.walk(dir)) {
                for (var path : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
            }
        }
    }
}
