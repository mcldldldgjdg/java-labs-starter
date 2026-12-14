package edu.course.lab08;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Считает корректные записи в UTF-8 текстовом файле формата
 * id;title;category;estimatedHours;status (как в лабораторной №5).
 * Некорректные строки пропускаются, ошибки чтения передаются вызывающему коду.
 */
public final class TextRecordCounter {
    private static final Set<String> STATUSES =
            Set.of("TODO", "IN_PROGRESS", "DONE", "READY");

    private TextRecordCounter() {
    }

    public static Integer countValidRecords(Path path) throws IOException {
        Objects.requireNonNull(path, "path");
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        int count = 0;
        for (String line : lines) {
            if (isValidRecord(line)) {
                count++;
            }
        }
        return count;
    }

    static boolean isValidRecord(String line) {
        if (line == null) {
            return false;
        }
        String[] parts = line.split(";", -1);
        if (parts.length != 5) {
            return false;
        }
        if (parts[0].isBlank() || parts[1].isBlank() || parts[2].isBlank()) {
            return false;
        }
        if (!STATUSES.contains(parts[4].trim())) {
            return false;
        }
        try {
            return Integer.parseInt(parts[3].trim()) >= 0;
        } catch (NumberFormatException exception) {
            return false;
        }
    }
}
