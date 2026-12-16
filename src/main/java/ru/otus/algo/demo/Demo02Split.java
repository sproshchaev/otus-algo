package ru.otus.algo.demo;

import java.nio.file.Path;
import java.util.Arrays;

public class Demo02Split {
    public static void main(String[] args) throws Exception {
        try (var work = new DemoFiles.Workspace(DemoFiles.DATA)) {
            Path input = DemoFiles.sample(work.dir);
            System.out.println("Вход " + Arrays.toString(DemoFiles.smallFile(input)));
            var runs = ExternalSort.split(input, work.dir, 4);
            for (int i = 0; i < runs.size(); i++) {
                long[] block = DemoFiles.smallFile(runs.get(i));
                System.out.printf("%c  used = %d  %s%n", 'A' + i, block.length, Arrays.toString(block));
            }
            System.out.println("На стыках серий порядок нарушен: 9 > 0 и 8 > -3.");
        }
    }
}
