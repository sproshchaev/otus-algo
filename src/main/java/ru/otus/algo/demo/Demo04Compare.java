package ru.otus.algo.demo;

public class Demo04Compare {
    public static void main(String[] args) throws Exception {
        if (!LimitedHeap.ready(Demo04Compare.class)) return;
        try (var work = new DemoFiles.Workspace(DemoFiles.DATA)) {
            var input = work.dir.resolve("input.bin");
            DemoFiles.generate(input, 10_000_000);
            var expected = DemoFiles.inspect(input, false);

            for (int chunkSize : new int[]{2_000_000, 4_000_000}) {
                try (var pass = new DemoFiles.Workspace(work.dir)) {
                    System.out.printf("%nБлок %d МБ, k = 4%n", chunkSize * Long.BYTES / 1_000_000);
                    var result = ExternalSort.sort(input, pass.dir, chunkSize, 4);
                    DemoFiles.verify(expected, result.file());
                }
            }
        }
    }
}
