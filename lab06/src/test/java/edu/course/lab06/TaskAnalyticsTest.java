
package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TaskAnalyticsTest {

    private ProjectTask task(
            String id,
            String category,
            TaskStatus status,
            int hours) {

        return new ProjectTask(
            id,
            "Задача " + id,
            category,
            hours,
            status
        );
    }

    @Test
    void countsTasksByStatus() {
        List<ProjectTask> tasks = List.of(
            task("T-1", "backend", TaskStatus.TODO, 5),
            task("T-2", "frontend", TaskStatus.TODO, 3),
            task("T-3", "backend", TaskStatus.DONE, 8)
        );

        Map<TaskStatus, Integer> result =
                TaskAnalytics.countByStatus(tasks);

        assertEquals(
            Integer.valueOf(2),
            result.get(TaskStatus.TODO)
        );

        assertEquals(
            Integer.valueOf(1),
            result.get(TaskStatus.DONE)
        );

        assertEquals(2, result.size());
    }

    @Test
    void findsUniqueCategories() {
        List<ProjectTask> tasks = List.of(
            task("T-1", "backend", TaskStatus.TODO, 5),
            task("T-2", "frontend", TaskStatus.TODO, 3),
            task("T-3", "backend", TaskStatus.DONE, 8)
        );

        Set<String> result =
                TaskAnalytics.uniqueCategories(tasks);

        assertEquals(
            Set.of("backend", "frontend"),
            result
        );

        assertEquals(2, result.size());
    }

    @Test
    void sortsByHoursAndThenId() {
        ProjectTask third = task(
            "T-3", "backend", TaskStatus.TODO, 5
        );

        ProjectTask second = task(
            "T-2", "frontend", TaskStatus.READY, 2
        );

        ProjectTask first = task(
            "T-1", "testing", TaskStatus.DONE, 5
        );

        List<ProjectTask> tasks =
                List.of(third, second, first);

        List<ProjectTask> sorted =
                TaskAnalytics.sortedByEffortThenId(tasks);

        assertEquals(
            List.of(second, first, third),
            sorted
        );
    }

    @Test
    void doesNotChangeOriginalList() {
        ProjectTask first = task(
            "T-2", "backend", TaskStatus.TODO, 10
        );

        ProjectTask second = task(
            "T-1", "frontend", TaskStatus.DONE, 2
        );

        List<ProjectTask> tasks = new ArrayList<>(
            List.of(first, second)
        );

        List<ProjectTask> original =
                new ArrayList<>(tasks);

        TaskAnalytics.countByStatus(tasks);
        TaskAnalytics.uniqueCategories(tasks);

        List<ProjectTask> sorted =
                TaskAnalytics.sortedByEffortThenId(tasks);

        assertEquals(original, tasks);
        assertNotSame(tasks, sorted);
        assertSame(second, sorted.get(0));
    }

    @Test
    void emptyListReturnsEmptyResults() {
        List<ProjectTask> empty = List.of();

        assertTrue(
            TaskAnalytics.countByStatus(empty).isEmpty()
        );

        assertTrue(
            TaskAnalytics.uniqueCategories(empty).isEmpty()
        );

        assertTrue(
            TaskAnalytics.sortedByEffortThenId(empty).isEmpty()
        );
    }

    @Test
    void rejectsNullInputs() {
        assertThrows(
            IllegalArgumentException.class,
            () -> TaskAnalytics.countByStatus(null)
        );

        List<ProjectTask> tasks = new ArrayList<>();
        tasks.add(null);

        assertThrows(
            IllegalArgumentException.class,
            () -> TaskAnalytics.uniqueCategories(tasks)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> TaskAnalytics.sortedByEffortThenId(tasks)
        );
    }
}
