package ru.otus.algo.demo;

import java.nio.file.Files;

public class Demo06SortBillion {
    public static void main(String[] args) throws Exception {
        if (!LimitedHeap.ready(Demo06SortBillion.class)) return;
        var input = DemoFiles.INPUT;
        var output = DemoFiles.OUTPUT;
        if (!Files.exists(input) || DemoFiles.count(input) != DemoFiles.BILLION) {
            throw new IllegalStateException("Сначала нужен файл из Demo05GenerateBillion.");
        }
        System.out.println("Читаю исходный файл для проверки суммы и XOR.");
        var expected = DemoFiles.inspect(input, false);
        if (Files.exists(output)) {
            System.out.println("Результат уже есть. Проверяю его без повторной сортировки.");
            DemoFiles.verify(expected, output);
            return;
        }
        DemoFiles.requireSpace(17_000_000_000L);
        try (var work = new DemoFiles.Workspace(DemoFiles.DATA)) {
            System.out.println("Блок 128 МБ, k = 64. Формирую серии.");
            var result = ExternalSort.sort(input, work.dir, 16_000_000, 64);
            DemoFiles.verify(expected, result.file());
            Files.move(result.file(), output);
            System.out.println("Результат " + output.toAbsolutePath());
        }
    }
}
