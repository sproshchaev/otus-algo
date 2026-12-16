package ru.otus.algo.demo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class ExternalSortTest {
    @TempDir Path dir;

    @Test
    void lastBlockDoesNotContainStaleValues() throws IOException {
        var runs = ExternalSort.split(DemoFiles.sample(dir), dir, 4);
        assertEquals(3, runs.size());
        assertArrayEquals(new long[]{1, 4, 7, 9}, DemoFiles.smallFile(runs.get(0)));
        assertArrayEquals(new long[]{0, 2, 4, 8}, DemoFiles.smallFile(runs.get(1)));
        assertArrayEquals(new long[]{-3, 6}, DemoFiles.smallFile(runs.get(2)));
    }

    @ParameterizedTest
    @CsvSource({"4,3,3,1", "4,2,3,2", "2,4,5,2", "4,4,3,1", "10,2,1,0", "1,2,10,4"})
    void slideExamples(int chunk, int k, int runs, int levels) throws IOException {
        var input = DemoFiles.sample(dir);
        var result = ExternalSort.sort(input, dir, chunk, k);
        assertEquals(runs, result.initialRuns());
        assertEquals(levels, result.levels());
        assertEquals(160L * (1 + levels), result.bytesMoved());
        assertArrayEquals(new long[]{-3, 0, 1, 2, 4, 4, 6, 7, 8, 9}, DemoFiles.smallFile(result.file()));
        DemoFiles.verify(DemoFiles.inspect(input, false), result.file());
    }

    @Test
    void emptyInput() throws IOException {
        var input = Files.createFile(dir.resolve("empty-input.bin"));
        var result = ExternalSort.sort(input, dir, 4, 2);
        assertEquals(0, Files.size(result.file()));
        assertEquals(0, result.bytesMoved());
    }

    @Test
    void compareSignedLongsWithoutOverflow() throws IOException {
        var input = dir.resolve("input.bin");
        long[] values = {Long.MAX_VALUE, 0, -1, Long.MIN_VALUE, 0, Long.MAX_VALUE};
        try (var out = DemoFiles.writer(input)) {
            for (long value : values) out.writeLong(value);
        }
        Arrays.sort(values);
        assertArrayEquals(values, DemoFiles.smallFile(ExternalSort.sort(input, dir, 2, 2).file()));
    }

    @Test
    void refuseInvalidParametersAndTruncatedFiles() throws IOException {
        var input = Files.write(dir.resolve("truncated.bin"), new byte[9]);
        assertThrows(IOException.class, () -> ExternalSort.split(input, dir, 4));
        assertThrows(IllegalArgumentException.class, () -> ExternalSort.sort(input, dir, 4, 1));
        assertThrows(IllegalArgumentException.class, () -> ExternalSort.split(input, dir, 0));
    }

    @Test
    void detectWrongOrderAndMissingRecords() throws IOException {
        var input = DemoFiles.sample(dir);
        var expected = DemoFiles.inspect(input, false);
        assertThrows(IOException.class, () -> DemoFiles.verify(expected, input));
        var shortFile = ExternalSort.split(input, dir, 4).get(0);
        assertThrows(IOException.class, () -> DemoFiles.verify(expected, shortFile));
    }

    @Test
    void existingFileSurvivesFailedGeneration() throws IOException {
        var input = DemoFiles.sample(dir);
        var before = Files.readAllBytes(input);
        assertThrows(IOException.class, () -> DemoFiles.generate(input, 1));
        assertArrayEquals(before, Files.readAllBytes(input));
    }
}
