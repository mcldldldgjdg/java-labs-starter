package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Последовательная аналитика задач без внешней мутации и циклов. */
public final class DataAnalytics {
    private DataAnalytics() {
    }

    /** 1. Задачи с заданным статусом, в исходном порядке. */
    public static List<ProjectTask> filterByStatus(List<ProjectTask> tasks, TaskStatus status) {
        Objects.requireNonNull(status, "Статус не может быть null");
        return validate(tasks).stream()
                .filter(task -> task.getStatus() == status)
                .toList();
    }

    /** 2. Нормализованные категории в алфавитном порядке; повторы сохраняются. */
    public static List<String> sortedNormalizedCategories(List<ProjectTask> tasks) {
        return validate(tasks).stream()
                .map(task -> normalizeCategory(task.getCategory()))
                .sorted()
                .toList();
    }

    /** 3. Количество задач по категориям через groupingBy + counting. */
    public static Map<String, Long> countByCategory(List<ProjectTask> tasks) {
        return validate(tasks).stream()
                .collect(Collectors.groupingBy(
                        task -> normalizeCategory(task.getCategory()),
                        TreeMap::new,
                        Collectors.counting()));
    }

    /** 4. Задача с максимальной трудоёмкостью; для равенства берём больший ID. */
    public static Optional<ProjectTask> maxByEffort(List<ProjectTask> tasks) {
        return validate(tasks).stream()
                .max(Comparator.comparingInt(ProjectTask::getEstimatedHours)
                        .thenComparing(ProjectTask::getId));
    }

    /** 5. Сначала по часам, затем по ID; исходный список остаётся неизменным. */
    public static List<ProjectTask> sortedByEffortThenId(List<ProjectTask> tasks) {
        return validate(tasks).stream()
                .sorted(Comparator.comparingInt(ProjectTask::getEstimatedHours)
                        .thenComparing(ProjectTask::getId))
                .toList();
    }

    /** Дополнительное задание: средняя трудоёмкость по категориям. */
    public static Map<String, Double> averageEffortByCategory(List<ProjectTask> tasks) {
        return validate(tasks).stream()
                .collect(Collectors.groupingBy(
                        task -> normalizeCategory(task.getCategory()),
                        TreeMap::new,
                        Collectors.averagingInt(ProjectTask::getEstimatedHours)));
    }

    private static String normalizeCategory(String category) {
        return category.trim().toLowerCase(Locale.ROOT);
    }

    private static List<ProjectTask> validate(List<ProjectTask> tasks) {
        Objects.requireNonNull(tasks, "Список задач не может быть null");
        if (tasks.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Список задач не должен содержать null");
        }
        return tasks;
    }
}
