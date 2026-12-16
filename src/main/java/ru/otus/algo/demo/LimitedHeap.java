package ru.otus.algo.demo;

import java.io.IOException;
import java.nio.file.Path;

final class LimitedHeap {
    // Из IDEA запускаем тот же класс в JVM с лимитом из презентации.
    static boolean ready(Class<?> demo) throws IOException, InterruptedException {
        if (Runtime.getRuntime().maxMemory() <= 256L * 1024 * 1024) return true;
        if (Boolean.getBoolean("demo.limited")) {
            throw new IllegalStateException("Проверьте параметры памяти JVM");
        }

        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        System.out.println("Запуск " + demo.getSimpleName() + " с -Xmx256m");
        int status = new ProcessBuilder(java, "-Xmx256m", "-Ddemo.limited=true", "-Dfile.encoding=UTF-8",
                "-cp", System.getProperty("java.class.path"), demo.getName())
                .inheritIO().start().waitFor();
        if (status != 0) throw new IOException("Код завершения JVM " + status);
        return false;
    }
}
