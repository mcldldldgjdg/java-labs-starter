
package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class TaskAnalytics {

    private TaskAnalytics() {
    }

    private static void validate(
            List<ProjectTask> tasks) {

        if (tasks == null) {
            throw new IllegalArgumentException(
                "Список задач не может быть null"
            );
        }

        for (ProjectTask task : tasks) {
            if (task == null) {
                throw new IllegalArgumentException(
                    "Задача не может быть null"
                );
            }
        }
    }

    public static Map<TaskStatus, Integer> countByStatus(
            List<ProjectTask> tasks) {

        validate(tasks);

        Map<TaskStatus, Integer> counts =
                new EnumMap<>(TaskStatus.class);

        for (ProjectTask task : tasks) {
            TaskStatus status = task.getStatus();

            counts.put(
                status,
                counts.getOrDefault(status, 0) + 1
            );
        }

        return counts;
    }

    public static Set<String> uniqueCategories(
            List<ProjectTask> tasks) {

        validate(tasks);

        Set<String> categories =
                new LinkedHashSet<>();

        for (ProjectTask task : tasks) {
            categories.add(task.getCategory());
        }

        return categories;
    }

    public static List<ProjectTask> sortedByEffortThenId(
            List<ProjectTask> tasks) {

        validate(tasks);

        List<ProjectTask> result =
                new ArrayList<>(tasks);

        result.sort(
            Comparator
                .comparingInt(ProjectTask::getEstimatedHours)
                .thenComparing(ProjectTask::getId)
        );

        return result;
    }
}
