
package edu.course.lab06;

public final class ProjectTask {

    private final String id;
    private final String title;
    private final String category;
    private final int estimatedHours;
    private final TaskStatus status;

    public ProjectTask(
            String id,
            String title,
            String category,
            int estimatedHours,
            TaskStatus status) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                "ID не может быть пустым"
            );
        }

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException(
                "Название не может быть пустым"
            );
        }

        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException(
                "Категория не может быть пустой"
            );
        }

        if (estimatedHours < 0) {
            throw new IllegalArgumentException(
                "Часы не могут быть отрицательными"
            );
        }

        if (status == null) {
            throw new IllegalArgumentException(
                "Статус не может быть null"
            );
        }

        this.id = id.trim();
        this.title = title.trim();
        this.category = category.trim();
        this.estimatedHours = estimatedHours;
        this.status = status;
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
