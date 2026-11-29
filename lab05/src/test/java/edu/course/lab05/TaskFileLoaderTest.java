package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TaskFileLoaderTest {

    private static final String HEADER =
            "id;title;category;estimatedHours;status";

    @TempDir
    Path tempDir;

    private Path writeFile(String... lines)
            throws IOException {

        Path file = tempDir.resolve("tasks.txt");

        Files.write(
            file,
            List.of(lines),
            StandardCharsets.UTF_8
        );

        return file;
    }

    @Test
    void loadsCorrectFile() throws IOException {

        Path file = writeFile(
            HEADER,
            "T-101;Prepare release;backend;8;READY",
            "T-102;Write tests;testing;5;TODO"
        );

        LoadResult result =
                new TaskFileLoader().load(file);

        assertEquals(2, result.getTasks().size());
        assertTrue(result.getErrors().isEmpty());

        ProjectTask first = result.getTasks().get(0);

        assertEquals("T-101", first.getId());
        assertEquals("Prepare release", first.getTitle());
        assertEquals("backend", first.getCategory());
        assertEquals(8, first.getEstimatedHours());
        assertEquals(TaskStatus.READY, first.getStatus());
    }

    @Test
    void readsUnicodeText() throws IOException {

        Path file = writeFile(
            HEADER,
            "T-1;Создать отчёт;разработка;3;READY"
        );

        LoadResult result =
                new TaskFileLoader().load(file);

        assertEquals(1, result.getTasks().size());

        assertEquals(
            "Создать отчёт",
            result.getTasks().get(0).getTitle()
        );

        assertEquals(
            "разработка",
            result.getTasks().get(0).getCategory()
        );
    }

    @Test
    void reportsEmptyField() throws IOException {

        Path file = writeFile(
            HEADER,
            "T-1;;backend;8;READY"
        );

        LoadResult result =
                new TaskFileLoader().load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());

        assertEquals(
            "title",
            result.getErrors().get(0).getField()
        );

        assertEquals(
            2,
            result.getErrors().get(0).getLineNumber()
        );
    }

    @Test
    void reportsInvalidNumber() throws IOException {

        Path file = writeFile(
            HEADER,
            "T-1;Test;backend;bad;READY"
        );

        LoadResult result =
                new TaskFileLoader().load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());

        assertEquals(
            "estimatedHours",
            result.getErrors().get(0).getField()
        );
    }

    @Test
    void reportsNegativeHours() throws IOException {

        Path file = writeFile(
            HEADER,
            "T-1;Test;backend;-5;READY"
        );

        LoadResult result =
                new TaskFileLoader().load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());
    }

    @Test
    void reportsUnknownStatus() throws IOException {

        Path file = writeFile(
            HEADER,
            "T-1;Test;backend;8;UNKNOWN"
        );

        LoadResult result =
                new TaskFileLoader().load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());

        assertEquals(
            "status",
            result.getErrors().get(0).getField()
        );
    }

    @Test
    void reportsWrongColumnCount() throws IOException {

        Path file = writeFile(
            HEADER,
            "T-1;Test;backend;8",
            "T-2;Test;backend;8;READY;EXTRA"
        );

        LoadResult result =
                new TaskFileLoader().load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(2, result.getErrors().size());

        assertEquals(
            "row",
            result.getErrors().get(0).getField()
        );
    }

    @Test
    void continuesAfterInvalidRow() throws IOException {

        Path file = writeFile(
            HEADER,
            "T-1;Первая;backend;8;READY",
            "T-2;Ошибка;frontend;bad;TODO",
            "T-3;Третья;testing;4;DONE"
        );

        LoadResult result =
                new TaskFileLoader().load(file);

        assertEquals(2, result.getTasks().size());
        assertEquals(1, result.getErrors().size());

        assertEquals(
            "T-1",
            result.getTasks().get(0).getId()
        );

        assertEquals(
            "T-3",
            result.getTasks().get(1).getId()
        );

        assertEquals(
            3,
            result.getErrors().get(0).getLineNumber()
        );
    }

    @Test
    void missingFilePreservesCause() {

        Path missing = tempDir.resolve("missing.txt");

        DataLoadingException exception = assertThrows(
            DataLoadingException.class,
            () -> new TaskFileLoader().load(missing)
        );

        assertNotNull(exception.getCause());

        assertInstanceOf(
            IOException.class,
            exception.getCause()
        );
    }

    @Test
    void rejectsWrongHeader() throws IOException {

        Path file = writeFile(
            "wrong;header",
            "T-1;Test;backend;8;READY"
        );

        DataLoadingException exception = assertThrows(
            DataLoadingException.class,
            () -> new TaskFileLoader().load(file)
        );

        assertNotNull(exception.getCause());
    }
}