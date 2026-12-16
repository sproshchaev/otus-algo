package ru.otus.algo.demo;

import java.nio.file.Files;

public class Demo05GenerateBillion {
    public static void main(String[] args) throws Exception {
        var input = DemoFiles.INPUT;
        System.out.println("Входной файл " + input.toAbsolutePath());
        if (Files.exists(input)) {
            if (DemoFiles.count(input) != DemoFiles.BILLION) {
                throw new IllegalStateException("У существующего файла другой размер. Файл сохранен без изменений.");
            }
            System.out.println("Файл на 8 ГБ уже есть. Повторная генерация не требуется.");
            return;
        }
        DemoFiles.requireSpace(9_000_000_000L);
        try (var work = new DemoFiles.Workspace(DemoFiles.DATA)) {
            var temp = work.dir.resolve("input.part");
            System.out.println("Запись миллиарда чисел, начальное значение генератора 42.");
            DemoFiles.generate(temp, DemoFiles.BILLION);
            Files.move(temp, input);
            System.out.println("Размер, байт: " + Files.size(input));
        }
    }
}
