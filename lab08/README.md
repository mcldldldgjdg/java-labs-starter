# Лабораторная работа 8: Конкурентная обработка

Условие: [`assignments/lab08-concurrency.md`](../assignments/lab08-concurrency.md).

Из корня репозитория запустите:

```bash
./mvnw -pl lab08 test
```

Windows PowerShell: `.\\mvnw.cmd -pl lab08 test`.

Основной код размещайте в `src/main/java/edu/course/lab08/`, тесты — в `src/test/java/edu/course/lab08/`. В начале каждого Java-файла укажите `package edu.course.lab08;`.

Модуль независим от остальных лабораторных. Если нужны модели из предыдущей работы, перенесите и при необходимости адаптируйте только нужные классы в этот модуль. Начальная успешная сборка не является выполнением задания: создайте реализацию и собственные тесты по условию.

В этом модуле уже даны `TaskFunction<T,R>` и `TaskResult<R>`. В `BatchProcessor<T,R>` оба метода пока выбрасывают `UnsupportedOperationException`: замените эти заглушки своей реализацией и добавьте тесты. Никакие исходные тесты не вызывают заглушки, поэтому стартовая сборка проходит.

---

## Описание выполненной работы

Исходные заглушки `BatchProcessor<T,R>` заменены реализацией. Файлы `TaskFunction.java` и `TaskResult.java` оставлены из шаблона преподавателя без изменений.

## Подготовительная часть

`CallablePreparation.run()` создаёт три `Callable<Integer>` со значениями
10, 20 и 30. Используется `Executors.newFixedThreadPool(2)`. Все `Future`
сохраняются в порядке отправки, и собирается результат `[10, 20, 30]`.
Владелец executor закрывает его через `shutdown()` в блоке `finally`.

## Обязательная часть

Исходные контракты `TaskFunction<T, R>` и `TaskResult<R>` сохранены.

В `BatchProcessor<T, R>` реализованы два метода:

- `processSequentially(...)`: последовательно вызывает функцию и возвращает
  отдельный `TaskResult` для каждого элемента.
- `processConcurrently(...)`: создаёт `Callable` для каждого элемента,
  отправляет их в переданный `ExecutorService`, сохраняет `Future` в порядке
  входа и собирает результаты. Ошибка одной задачи не уничтожает другие.

`TaskResult` содержит индекс входного элемента и либо значение, либо исключение.
Входной список не изменяется. Задачи не записывают в общую изменяемую коллекцию.
Переданный executor не закрывается внутри `BatchProcessor`: им управляет вызывающий код.

## Вариант «Программная инженерия»

`TextRecordCounter.countValidRecords(Path)` читает независимый UTF-8 файл
и подсчитывает корректные строки формата из пятой лабораторной:

`id;title;category;estimatedHours;status`

Требования: ровно 5 полей, непустые `id`, `title`, `category`,
целое неотрицательное `estimatedHours`, статус из `TODO`, `IN_PROGRESS`, `DONE`, `READY`.
Некорректные строки пропускаются, а ошибка чтения файла превращается
в `TaskResult.failure(...)` при вызове через `BatchProcessor`.

Пример:

```java
BatchProcessor<Path, Integer> processor = new BatchProcessor<>();
ExecutorService executor = Executors.newFixedThreadPool(2);
try {
    List<TaskResult<Integer>> results = processor.processConcurrently(
            files, TextRecordCounter::countValidRecords, executor);
} finally {
    executor.shutdown();
}
```

## Дополнительная часть

При прерывании вызывающего потока конкурентный метод отменяет ещё выполняющиеся
`Future` через `cancel(true)`, восстанавливает флаг прерывания и повторно
выбрасывает `InterruptedException`. Тест проверяет это без `Thread.sleep()`.

## Тестирование

- `CallablePreparationTest` — подготовительная часть.
- `BatchProcessorTest` — пустой набор, порядок, ошибки, неизменность входа,
  владение executor, параллельность и interruption.
- `TextRecordCounterTest` — подсчёт корректных записей, ошибка отсутствующего
  файла и совпадение последовательного и конкурентного результатов.

Не проверяется обязательное ускорение многопоточной версии, поскольку
оно зависит от машины и характера нагрузки.
