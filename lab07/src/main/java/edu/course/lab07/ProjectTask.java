package edu.course.lab07;

import java.util.Objects;

/** Неизменяемая модель задачи для аналитики. */
public final class ProjectTask {
    private final String id;
    private final String title;
    private final String category;
    private final int estimatedHours;
    private final TaskStatus status;

    public ProjectTask(String id, String title, String category,
                       int estimatedHours, TaskStatus status) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID задачи не может быть пустым");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Название задачи не может быть пустым");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Категория задачи не может быть пустой");
        }
        if (estimatedHours < 0) {
            throw new IllegalArgumentException("Трудоёмкость не может быть отрицательной");
        }
        this.id = id;
        this.title = title;
        this.category = category;
        this.estimatedHours = estimatedHours;
        this.status = Objects.requireNonNull(status, "Статус задачи не может быть null");
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public int getEstimatedHours() {
        return estimatedHours;
    }

    public TaskStatus getStatus() {
        return status;
    }
}
