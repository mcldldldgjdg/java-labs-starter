package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextRecordCounterTest {
    @Test
    void countsOnlyValidRecords() throws IOException {
        Path file = Files.createTempFile("lab08-records-", ".txt");
        try {
            Files.write(file, List.of(
                    "T-1;Server;backend;8;TODO",
                    "T-2;Website;frontend;3;DONE",
                    "T-3;Bad hours;backend;-2;TODO",
                    "wrong;number;of;fields",
                    "T-4;Wrong status;testing;1;UNKNOWN",
                    "T-5;Database;backend;0;IN_PROGRESS"), StandardCharsets.UTF_8);
            assertEquals(3, TextRecordCounter.countValidRecords(file));
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void missingFileProducesFailureButOtherFilesSucceed() throws Exception {
        Path valid = Files.createTempFile("lab08-valid-", ".txt");
        Path missing = valid.resolveSibling(valid.getFileName() + ".not-found");
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Files.writeString(valid, "T-1;Server;backend;8;TODO\n", StandardCharsets.UTF_8);
            BatchProcessor<Path, Integer> processor = new BatchProcessor<>();
            List<TaskResult<Integer>> results = processor.processConcurrently(
                    List.of(valid, missing, valid), TextRecordCounter::countValidRecords, executor);
            assertEquals(3, results.size());
            assertEquals(1, results.get(0).value());
            assertTrue(!results.get(1).isSuccess());
            assertTrue(results.get(1).error() instanceof IOException);
            assertEquals(1, results.get(2).value());
            assertEquals(2, results.get(2).index());
        } finally {
            executor.shutdownNow();
            Files.deleteIfExists(valid);
        }
    }

    @Test
    void sequentialAndConcurrentFileResultsAgree() throws Exception {
        Path first = Files.createTempFile("lab08-first-", ".txt");
        Path second = Files.createTempFile("lab08-second-", ".txt");
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Files.writeString(first, "T-1;A;backend;1;DONE\n", StandardCharsets.UTF_8);
            Files.writeString(second, "T-2;B;frontend;2;TODO\nT-3;C;testing;3;READY\n", StandardCharsets.UTF_8);
            List<Path> paths = List.of(first, second);
            BatchProcessor<Path, Integer> processor = new BatchProcessor<>();
            List<TaskResult<Integer>> seq =
                    processor.processSequentially(paths, TextRecordCounter::countValidRecords);
            List<TaskResult<Integer>> concurrent =
                    processor.processConcurrently(paths, TextRecordCounter::countValidRecords, executor);
            assertEquals(1, seq.get(0).value());
            assertEquals(2, seq.get(1).value());
            assertEquals(seq.get(0).value(), concurrent.get(0).value());
            assertEquals(seq.get(1).value(), concurrent.get(1).value());
        } finally {
            executor.shutdownNow();
            Files.deleteIfExists(first);
            Files.deleteIfExists(second);
        }
    }
}
