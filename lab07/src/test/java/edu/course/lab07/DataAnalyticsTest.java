package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {
    private static ProjectTask task(String id, String category, int hours, TaskStatus status) {
        return new ProjectTask(id, "Задача " + id, category, hours, status);
    }

    @Test
    void filterReturnsOnlyRequestedStatusInOriginalOrder() {
        ProjectTask first = task("T-1", "backend", 3, TaskStatus.TODO);
        ProjectTask second = task("T-2", "frontend", 5, TaskStatus.DONE);
        ProjectTask third = task("T-3", "backend", 8, TaskStatus.TODO);

        assertEquals(List.of(first, third),
                DataAnalytics.filterByStatus(List.of(first, second, third), TaskStatus.TODO));
    }

    @Test
    void filterMayReturnEmptyList() {
        assertTrue(DataAnalytics.filterByStatus(
                List.of(task("T-1", "backend", 3, TaskStatus.TODO)), TaskStatus.DONE).isEmpty());
    }

    @Test
    void categoriesAreNormalizedAndSortedAndDuplicatesPreserved() {
        List<ProjectTask> tasks = List.of(
                task("T-1", " Backend ", 3, TaskStatus.TODO),
                task("T-2", "frontend", 4, TaskStatus.DONE),
                task("T-3", "BACKEND", 5, TaskStatus.READY));

        assertEquals(List.of("backend", "backend", "frontend"),
                DataAnalytics.sortedNormalizedCategories(tasks));
    }

    @Test
    void countingUsesNormalizedCategoriesAndMultipleGroups() {
        List<ProjectTask> tasks = List.of(
                task("T-1", " Backend ", 3, TaskStatus.TODO),
                task("T-2", "frontend", 4, TaskStatus.DONE),
                task("T-3", "BACKEND", 5, TaskStatus.IN_PROGRESS));

        Map<String, Long> actual = DataAnalytics.countByCategory(tasks);
        assertEquals(Map.of("backend", 2L, "frontend", 1L), actual);
        assertEquals(List.of("backend", "frontend"), new ArrayList<>(actual.keySet()));
    }

    @Test
    void maxByEffortReturnsPresentOptional() {
        ProjectTask hardest = task("T-3", "backend", 15, TaskStatus.TODO);
        Optional<ProjectTask> result = DataAnalytics.maxByEffort(List.of(
                task("T-1", "frontend", 2, TaskStatus.DONE),
                hardest,
                task("T-2", "frontend", 5, TaskStatus.READY)));

        assertTrue(result.isPresent());
        assertSame(hardest, result.orElseThrow());
    }

    @Test
    void maxByEffortIsEmptyForEmptyInput() {
        assertTrue(DataAnalytics.maxByEffort(List.of()).isEmpty());
    }

    @Test
    void maxByEffortUsesIdAsTieBreaker() {
        ProjectTask first = task("T-1", "backend", 10, TaskStatus.TODO);
        ProjectTask second = task("T-2", "backend", 10, TaskStatus.DONE);
        assertSame(second, DataAnalytics.maxByEffort(List.of(first, second)).orElseThrow());
    }

    @Test
    void sortsByHoursThenIdWhenPrimaryKeysEqual() {
        ProjectTask t3 = task("T-3", "backend", 9, TaskStatus.TODO);
        ProjectTask t2 = task("T-2", "frontend", 3, TaskStatus.DONE);
        ProjectTask t1 = task("T-1", "backend", 3, TaskStatus.TODO);

        List<ProjectTask> sorted = DataAnalytics.sortedByEffortThenId(List.of(t3, t2, t1));
        assertEquals(List.of(t1, t2, t3), sorted);
        assertSame(t1, sorted.get(0));
    }

    @Test
    void originalInputUnchangedAfterEveryOperation() {
        List<ProjectTask> tasks = new ArrayList<>(List.of(
                task("T-3", " backend ", 8, TaskStatus.TODO),
                task("T-1", "frontend", 2, TaskStatus.DONE),
                task("T-2", "Backend", 4, TaskStatus.TODO)));
        List<ProjectTask> original = new ArrayList<>(tasks);

        DataAnalytics.filterByStatus(tasks, TaskStatus.TODO);
        DataAnalytics.sortedNormalizedCategories(tasks);
        DataAnalytics.countByCategory(tasks);
        DataAnalytics.maxByEffort(tasks);
        DataAnalytics.sortedByEffortThenId(tasks);
        DataAnalytics.averageEffortByCategory(tasks);

        assertEquals(original, tasks);
        assertSame(original.get(0), tasks.get(0));
    }

    @Test
    void oneElementWorksForAllOperations() {
        ProjectTask only = task("T-1", " Backend ", 7, TaskStatus.READY);
        List<ProjectTask> tasks = List.of(only);

        assertEquals(List.of(only), DataAnalytics.filterByStatus(tasks, TaskStatus.READY));
        assertEquals(List.of("backend"), DataAnalytics.sortedNormalizedCategories(tasks));
        assertEquals(Map.of("backend", 1L), DataAnalytics.countByCategory(tasks));
        assertSame(only, DataAnalytics.maxByEffort(tasks).orElseThrow());
        assertEquals(List.of(only), DataAnalytics.sortedByEffortThenId(tasks));
    }

    @Test
    void emptyInputWorksForAllOperations() {
        List<ProjectTask> empty = List.of();

        assertTrue(DataAnalytics.filterByStatus(empty, TaskStatus.TODO).isEmpty());
        assertTrue(DataAnalytics.sortedNormalizedCategories(empty).isEmpty());
        assertTrue(DataAnalytics.countByCategory(empty).isEmpty());
        assertTrue(DataAnalytics.maxByEffort(empty).isEmpty());
        assertTrue(DataAnalytics.sortedByEffortThenId(empty).isEmpty());
        assertTrue(DataAnalytics.averageEffortByCategory(empty).isEmpty());
    }

    @Test
    void extraTaskAveragesHoursPerNormalizedCategory() {
        Map<String, Double> averages = DataAnalytics.averageEffortByCategory(List.of(
                task("T-1", "BACKEND", 2, TaskStatus.TODO),
                task("T-2", " backend ", 8, TaskStatus.DONE),
                task("T-3", "frontend", 7, TaskStatus.READY)));

        assertEquals(Map.of("backend", 5.0, "frontend", 7.0), averages);
    }

    @Test
    void rejectsNullListAndNullTask() {
        assertThrows(NullPointerException.class, () -> DataAnalytics.countByCategory(null));
        List<ProjectTask> withNull = Arrays.asList(
                task("T-1", "backend", 1, TaskStatus.TODO), null);
        assertThrows(IllegalArgumentException.class,
                () -> DataAnalytics.sortedByEffortThenId(withNull));
    }

    @Test
    void rejectsNullRequestedStatus() {
        assertThrows(NullPointerException.class,
                () -> DataAnalytics.filterByStatus(List.of(), null));
    }

    @Test
    void rejectsInvalidTaskFields() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProjectTask("", "Title", "backend", 1, TaskStatus.TODO));
        assertThrows(IllegalArgumentException.class,
                () -> new ProjectTask("T-1", " ", "backend", 1, TaskStatus.TODO));
        assertThrows(IllegalArgumentException.class,
                () -> new ProjectTask("T-1", "Title", " ", 1, TaskStatus.TODO));
        assertThrows(IllegalArgumentException.class,
                () -> new ProjectTask("T-1", "Title", "backend", -1, TaskStatus.TODO));
        assertThrows(NullPointerException.class,
                () -> new ProjectTask("T-1", "Title", "backend", 1, null));
    }
}
