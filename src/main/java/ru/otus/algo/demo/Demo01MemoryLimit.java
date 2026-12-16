package ru.otus.algo.demo;

import java.util.Arrays;

public class Demo01MemoryLimit {
    public static void main(String[] args) throws Exception {
        if (!LimitedHeap.ready(Demo01MemoryLimit.class)) return;
        System.out.println("Куча JVM, МиБ: " + Runtime.getRuntime().maxMemory() / 1024 / 1024);
        System.out.println("Данные массива, байт: " + 1_000_000_000L * Long.BYTES);
        try {
            long[] all = new long[1_000_000_000];
            Arrays.sort(all);
        } catch (OutOfMemoryError expected) {
            System.out.println(expected);
            System.out.println("Память закончилась на создании массива. До Arrays.sort дело не дошло.");
        }
    }
}
