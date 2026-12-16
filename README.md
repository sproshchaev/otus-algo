# otus-algo

[![Java](https://img.shields.io/badge/Java-17%2B-E43222?logo=openjdk&logoColor=white)](https://www.java.com/)

**Сергей Прощаев**

[![Website](https://img.shields.io/badge/prosoft.pages.dev-blue?logo=googlechrome&logoColor=white)](https://prosoft.pages.dev)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-sproshchaev-0A66C2)](https://www.linkedin.com/in/sproshchaev/)
[![Habr](https://img.shields.io/badge/Habr-sproshchaev-65A3BE?logo=habr&logoColor=white)](https://habr.com/ru/users/sproshchaev/)

---

Примеры с открытых уроков и вебинаров курса [Алгоритмы и структуры данных](https://otus.ru/lessons/algorithm/) в OTUS.

- [17.12.2026. Миллиард чисел и мало памяти](#ou-01)
- [21.12.2026. Вероятностные структуры данных](#ou-02)

<a id="ou-01"></a>
## 1. Открытый урок 17.12.2026

[Миллиард чисел и мало памяти: как отсортировать то, что не помещается в RAM](https://otus.ru/lessons/algorithm/#event-7687)

Миллиард чисел типа `long` занимает 8 ГБ. Я ограничил размер кучи Java до 256 МиБ. Как в этих условиях получить один отсортированный файл и не потерять повторы?

Для разбора я взял десять чисел и массив на четыре элемента. По этому примеру можно вручную проверить каждый шаг слияния. На большом файле работает тот же код.

[Примеры](#examples) · [Быстрый старт](#start) · [Разбор](#merge) · [Замеры](#measurements) · [Файлы](#files) · [Ссылки](#links)

<a id="examples"></a>
## 2. Примеры к слайдам

| № | Класс | Слайды | Что увидим в консоли |
|---|---|---|---|
| 1 | [Demo01MemoryLimit](src/main/java/ru/otus/algo/demo/Demo01MemoryLimit.java) | 13-14 | Ожидаемый OutOfMemoryError при создании массива |
| 2 | [Demo02Split](src/main/java/ru/otus/algo/demo/Demo02Split.java) | 15-20 | Три серии из 4, 4 и 2 чисел |
| 3 | [Demo03Merge](src/main/java/ru/otus/algo/demo/Demo03Merge.java) | 21-27 | Значения A, B, C перед извлечением минимума |
| 4 | [Demo04Compare](src/main/java/ru/otus/algo/demo/Demo04Compare.java) | 28-33 | Два размера блока, число проходов и время |
| 5 | [Demo05GenerateBillion](src/main/java/ru/otus/algo/demo/Demo05GenerateBillion.java) | 32, 39 | Генерация файла на 8 ГБ или проверка его размера |
| 6 | [Demo06SortBillion](src/main/java/ru/otus/algo/demo/Demo06SortBillion.java) | 34, 39 | Внешняя сортировка либо проверка готового результата |

На открытом уроке я запускаю примеры 01-04 и показываю замеры на слайде 34. Для повторения этих примеров достаточно 400 МБ под данные. **Примеры 05 и 06 можно запустить отдельно по желанию.**

<a id="start"></a>
## 3. Быстрый старт

JDK 17 или выше, Maven 3.9. На занятии я использую OpenJDK 25.0.1. Для первых четырех примеров достаточно 400 МБ свободного места под данные.

В IntelliJ IDEA откройте корневой `pom.xml` как проект Maven. В пакете `ru.otus.algo.demo` откройте `Demo03Merge` и нажмите зеленый треугольник рядом с методом `main`. В консоли будут видны обе четверки. Для каждого примера есть отдельный `main`, аргументы не требуются.

Для запуска из терминала в корне проекта выполните сборку и тесты.

```bash
mvn test
```

Затем выберите пример.

Ограничение памяти

```bash
java -Xmx256m -cp target/classes ru.otus.algo.demo.Demo01MemoryLimit
```

Разбиение на серии

```bash
java -Xmx256m -cp target/classes ru.otus.algo.demo.Demo02Split
```

Пошаговое слияние

```bash
java -Xmx256m -cp target/classes ru.otus.algo.demo.Demo03Merge
```

Сравнение блоков

```bash
java -Xmx256m -cp target/classes ru.otus.algo.demo.Demo04Compare
```

Если в настройках IDE куча больше 256 МиБ, примеры 01, 04 и 06 запускают дочернюю JVM с `-Xmx256m`. Для отладки этих классов с точками останова задайте этот параметр в VM options конфигурации запуска.

<a id="merge"></a>
## 4. Как сохранить обе четверки

Входные числа `9 1 4 7 8 2 4 0 6 -3`. Метод [split](src/main/java/ru/otus/algo/demo/ExternalSort.java) сортирует только заполненную часть массива. В третьем блоке осталось два числа.

```text
A  used = 4  [1, 4, 7, 9]
B  used = 4  [0, 2, 4, 8]
C  used = 2  [-3, 6]
```

Если склеить файлы, за 9 пойдет 0. В методе `merge` я помещаю в `PriorityQueue` по одному курсору каждой серии. После записи минимума читаю следующее число из той же серии.

```text
   A   B   C     Выбор
   1   0  -3     -3 из C
   1   0   6      0 из B
   1   2   6      1 из A
   4   2   6      2 из B
   4   4   6      4 из A
   7   4   6      4 из B
```

При равных значениях первым идет курсор с меньшим номером. Итоговый ряд `-3 0 1 2 4 4 6 7 8 9` содержит все десять чисел.

<a id="measurements"></a>
## 5. Что меняет размер блока

В обоих запусках один и тот же файл на 80 МБ. Одновременно читаем до четырех серий. Первый проход создает серии, каждый следующий объединяет их группами. Одиночную серию в последней группе тоже копируем.

| Блок | Серий в начале | После первого слияния | Всего проходов | Чтение и запись |
|---|---:|---:|---:|---:|
| 16 МБ | 5 | 2 | 3 | 480 МБ |
| 32 МБ | 3 | 1 | 2 | 320 МБ |

В прогоне для слайда 34 блок вмещал 16 млн чисел, одновременно можно было открыть 64 серии. Получилось 62 серии по 128 МБ и одна на 64 МБ. Создание серий заняло 92,774 с, слияние 104,313 с. Генерацию и проверку я измерял отдельно. Время зависит от машины и нагрузки на диск.

<a id="files"></a>
## 6. Как сгенерировать миллиард чисел у себя

Для запуска с нуля оставьте на диске минимум 25 ГБ. В пике исходный файл, временные серии и результат занимают по 8 ГБ. При наличии исходного файла для сортировки потребуется еще 17 ГБ с учетом запаса.

В IntelliJ IDEA откройте [Demo05GenerateBillion](src/main/java/ru/otus/algo/demo/Demo05GenerateBillion.java) и нажмите зеленый треугольник у `main`. Генератор последовательно запишет миллиард псевдослучайных чисел типа `long` в `data/billion.bin`. Начальное значение `SplittableRandom(42)` фиксировано. В консоли появится размер 8 000 000 000 байт. Сборка, тесты и примеры 01-04 этот файл не создают.

Тот же запуск из терминала после `mvn test`

```bash
java -Xmx256m -cp target/classes ru.otus.algo.demo.Demo05GenerateBillion
```

Для сортировки запустите `main` класса [Demo06SortBillion](src/main/java/ru/otus/algo/demo/Demo06SortBillion.java) или выполните команду из корня проекта. Результат появится в `data/sorted.bin`.

```bash
java -Xmx256m -cp target/classes ru.otus.algo.demo.Demo06SortBillion
```

При повторном запуске пример 05 проверяет размер входа, а пример 06 читает оба файла и проверяет результат без повторной сортировки. Чтобы повторить саму сортировку, переместите `sorted.bin` из каталога `data` до запуска примера 06.

[DemoFiles](src/main/java/ru/otus/algo/demo/DemoFiles.java) читает и пишет знаковые 64-битные числа в формате `DataOutputStream.writeLong`, без заголовка. Программа сверяет порядок, количество чисел, сумму по модулю 2⁶⁴ и XOR. У разных наборов могут совпасть обе контрольные величины. Для коротких примеров [тесты](src/test/java/ru/otus/algo/demo/ExternalSortTest.java) сравнивают все элементы.

После проверки можно удалить `data/billion.bin` и `data/sorted.bin`, чтобы освободить 16 ГБ. Оба файла можно создать заново. Каталог `data/` исключен из Git. При принудительном завершении JVM на диске может остаться временный каталог `data/runs-*`.

<a id="links"></a>
## 7. Материалы

- [Очередь с приоритетом в Java](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/PriorityQueue.html)
- [Внешняя сортировка в PostgreSQL](https://doxygen.postgresql.org/tuplesort_8c_source.html)
- [Компакция в RocksDB](https://github.com/facebook/rocksdb/wiki/Compaction)

<a id="ou-02"></a>
## 8. Открытый урок 21.12.2026

[Вероятностные структуры данных: Bloom filter, Count-Min Sketch, HyperLogLog](https://otus.ru/lessons/algorithm/#event-7771)
