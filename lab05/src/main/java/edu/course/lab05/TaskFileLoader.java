package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class TaskFileLoader {

    private static final String HEADER =
            "id;title;category;estimatedHours;status";

    public LoadResult load(Path path) {

        if (path == null) {
            throw new IllegalArgumentException(
                "Путь не может быть null"
            );
        }

        List<String> lines;

        try {
            lines = Files.readAllLines(
                path, StandardCharsets.UTF_8
            );
        } catch (IOException e) {
            throw new DataLoadingException(
                "Не удалось прочитать файл: " + path, e
            );
        }

        if (lines.isEmpty()
                || !HEADER.equals(lines.get(0).trim())) {

            throw new DataLoadingException(
                "Неверный заголовок файла",
                new IllegalArgumentException(
                    "Ожидался: " + HEADER
                )
            );
        }

        List<ProjectTask> tasks = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {

            String line = lines.get(i);

            if (line.isBlank()) {
                continue;
            }

            int lineNumber = i + 1;

            String[] fields = line.split(";", -1);

            if (fields.length != 5) {
                errors.add(new ValidationError(
                    lineNumber,
                    "row",
                    "Ожидалось 5 полей, получено: "
                        + fields.length
                ));
                continue;
            }

            int errorsBefore = errors.size();

            String id = fields[0].trim();
            String title = fields[1].trim();
            String category = fields[2].trim();

            if (id.isEmpty()) {
                errors.add(new ValidationError(
                    lineNumber, "id",
                    "Пустой идентификатор"
                ));
            }

            if (title.isEmpty()) {
                errors.add(new ValidationError(
                    lineNumber, "title",
                    "Пустое название"
                ));
            }

            if (category.isEmpty()) {
                errors.add(new ValidationError(
                    lineNumber, "category",
                    "Пустая категория"
                ));
            }

            int hours = 0;

            try {
                hours = Integer.parseInt(
                    fields[3].trim()
                );

                if (hours < 0) {
                    errors.add(new ValidationError(
                        lineNumber,
                        "estimatedHours",
                        "Часы не могут быть отрицательными"
                    ));
                }

            } catch (NumberFormatException e) {
                errors.add(new ValidationError(
                    lineNumber,
                    "estimatedHours",
                    "Неверное целое число"
                ));
            }

            TaskStatus status = null;

            try {
                status = TaskStatus.valueOf(
                    fields[4].trim()
                );

            } catch (IllegalArgumentException e) {
                errors.add(new ValidationError(
                    lineNumber,
                    "status",
                    "Неизвестный статус"
                ));
            }

            if (errors.size() == errorsBefore) {
                tasks.add(new ProjectTask(
                    id, title, category, hours, status
                ));
            }
        }

        return new LoadResult(tasks, errors);
    }
}