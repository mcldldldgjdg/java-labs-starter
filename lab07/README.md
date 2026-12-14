# Лабораторная работа 7: Лямбды и Stream API

Условие: [`assignments/lab07-stream-api.md`](../assignments/lab07-stream-api.md).

Из корня репозитория запустите:

```bash
./mvnw -pl lab07 test
```

Windows PowerShell: `.\\mvnw.cmd -pl lab07 test`.

Основной код размещайте в `src/main/java/edu/course/lab07/`, тесты — в `src/test/java/edu/course/lab07/`. В начале каждого Java-файла укажите `package edu.course.lab07;`.

Модуль независим от остальных лабораторных. Если нужны модели из предыдущей работы, перенесите и при необходимости адаптируйте только нужные классы в этот модуль. Начальная успешная сборка не является выполнением задания: создайте реализацию и собственные тесты по условию.
# Лабораторная работа 7: Лямбды и Stream API

Условие: [`assignments/lab07-stream-api.md`](../assignments/lab07-stream-api.md).

Из корня репозитория запустите:

```bash
./mvnw -pl lab07 test
```

Windows PowerShell: `.\\mvnw.cmd -pl lab07 test`.

Основной код размещайте в `src/main/java/edu/course/lab07/`, тесты — в `src/test/java/edu/course/lab07/`. В начале каждого Java-файла укажите `package edu.course.lab07;`.

Модуль независим от остальных лабораторных. Если нужны модели из предыдущей работы, перенесите и при необходимости адаптируйте только нужные классы в этот модуль. Начальная успешная сборка не является выполнением задания: создайте реализацию и собственные тесты по условию.

## Реализовано

**Подготовительная часть:** класс `StringPipeline` получает новый список непустых строк в верхнем регистре, сортирует по длине и алфавиту. Результат для `java, "", git, maven, api`: `API, GIT, JAVA, MAVEN`. Исходный изменяемый список не изменяется.

**Основная часть (программная инженерия):** независимые `ProjectTask`, `TaskStatus` и `DataAnalytics`:

1. `filterByStatus` — `filter` и `toList`.
2. `sortedNormalizedCategories` — `map`, `sorted`, `toList`. Категории нормализуются `trim().toLowerCase(Locale.ROOT)`; повторения сохраняются.
3. `countByCategory` — `groupingBy` + `counting`, категории в алфавитном порядке (`TreeMap`).
4. `maxByEffort` — `max` с возвратом `Optional<ProjectTask>`; при равных часах выбирается больший строковый ID.
5. `sortedByEffortThenId` — сортировка по часам и ID (`Comparator`); входной список не изменяется.

**Дополнительная часть:** `averageEffortByCategory` — средняя трудоёмкость задач по нормализованным категориям через `groupingBy` + `averagingInt`.

Во всех методах аналитики используются последовательные stream-пайплайны без обычных циклов, без изменения внешних коллекций и без `parallelStream`. Результат формируется терминальными операциями; `Optional` обрабатывается через `isPresent()`, `isEmpty()` и `orElseThrow()` в тестах.

## Проверка

Выполните из корня репозитория в PowerShell:

```powershell
.\mvnw.cmd -pl lab07 clean test
```

Тесты в `StringPipelineTest` и `DataAnalyticsTest` проверяют подготовительную часть, пустые списки, один элемент, разные статусы и категории, нормализацию, группировку, одинаковые ключи сортировки, `Optional`, отсутствие изменения входного списка, валидацию и дополнительное задание.
