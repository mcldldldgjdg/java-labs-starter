package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Подготовительная часть: обработка строк последовательным Stream API. */
public final class StringPipeline {
    private StringPipeline() {
    }

    public static List<String> normalizeAndSort(List<String> strings) {
        Objects.requireNonNull(strings, "Список строк не может быть null");
        if (strings.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Список не должен содержать null");
        }

        return strings.stream()
                .filter(s -> !s.isEmpty())
                .map(s -> s.toUpperCase(Locale.ROOT))
                .sorted(Comparator.comparingInt(String::length)
                        .thenComparing(Comparator.naturalOrder()))
                .toList();
    }
}
