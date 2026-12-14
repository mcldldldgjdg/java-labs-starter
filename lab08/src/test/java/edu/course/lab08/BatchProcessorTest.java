package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class BatchProcessorTest {
    private final BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();

    @Test
    void sequentialEmptyInputs() {
        assertTrue(processor.processSequentially(List.of(), x -> x * 2).isEmpty());
    }

    @Test
    void sequentialResultsHaveOriginalIndexes() {
        List<TaskResult<Integer>> result =
                processor.processSequentially(List.of(3, 5, 7), x -> x * 2);
        assertEquals(3, result.size());
        for (int i = 0; i < result.size(); i++) {
            assertEquals(i, result.get(i).index());
            assertEquals(2 * List.of(3, 5, 7).get(i), result.get(i).value());
            assertTrue(result.get(i).isSuccess());
        }
    }

    @Test
    void sequentialFailureDoesNotLoseOtherResults() {
        List<TaskResult<Integer>> result = processor.processSequentially(
                List.of(1, 0, 2), x -> 10 / x);
        assertEquals(10, result.get(0).value());
        assertTrue(!result.get(1).isSuccess());
        assertTrue(result.get(1).error() instanceof ArithmeticException);
        assertEquals(5, result.get(2).value());
    }

    @Test
    void sequentialInputIsNotModified() {
        List<Integer> inputs = new ArrayList<>(List.of(3, 2, 1));
        List<Integer> before = List.copyOf(inputs);
        processor.processSequentially(inputs, x -> x + 1);
        assertEquals(before, inputs);
    }

    @Test
    void concurrentEmptyInputs() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            assertTrue(processor.processConcurrently(List.of(), x -> x, executor).isEmpty());
            assertTrue(!executor.isShutdown());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void concurrentResultsHaveOriginalIndexes() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(List.of(2, 3, 4), x -> x * x, executor);
            assertEquals(3, results.size());
            assertEquals(4, results.get(0).value());
            assertEquals(9, results.get(1).value());
            assertEquals(16, results.get(2).value());
            assertEquals(0, results.get(0).index());
            assertEquals(1, results.get(1).index());
            assertEquals(2, results.get(2).index());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void concurrentFailureDoesNotStopOtherTasks() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            List<TaskResult<Integer>> results = processor.processConcurrently(
                    List.of(1, 0, 2), x -> 10 / x, executor);
            assertTrue(results.get(0).isSuccess());
            assertTrue(!results.get(1).isSuccess());
            assertTrue(results.get(1).error() instanceof ArithmeticException);
            assertEquals(5, results.get(2).value());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void orderMatchesInputsEvenWhenSecondTaskFinishesFirst() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch secondFinished = new CountDownLatch(1);
        try {
            List<TaskResult<Integer>> results = processor.processConcurrently(
                    List.of(1, 2), value -> {
                        if (value == 1) {
                            if (!secondFinished.await(5, TimeUnit.SECONDS)) {
                                throw new IllegalStateException("Second task did not finish");
                            }
                        } else {
                            secondFinished.countDown();
                        }
                        return value * 10;
                    }, executor);
            assertEquals(10, results.get(0).value());
            assertEquals(20, results.get(1).value());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void concurrentDoesNotChangeInputAndDoesNotOwnExecutor() throws Exception {
        List<Integer> inputs = new ArrayList<>(List.of(3, 2, 1));
        List<Integer> before = List.copyOf(inputs);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processConcurrently(inputs, x -> x + 1, executor);
            assertEquals(before, inputs);
            assertTrue(!executor.isShutdown());
            assertEquals(99, executor.submit(() -> 99).get());
        } finally {
            executor.shutdown();
        }
        assertTrue(executor.isShutdown());
    }

    @Test
    void callerInterruptionPropagatesAndCancelsPendingTasks() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch tasksStarted = new CountDownLatch(2);
        CountDownLatch waitForever = new CountDownLatch(1);
        AtomicReference<InterruptedException> interruption = new AtomicReference<>();
        AtomicBoolean callerInterruptFlag = new AtomicBoolean(false);
        CountDownLatch workerInterrupted = new CountDownLatch(1);
        Thread caller = new Thread(() -> {
            try {
                processor.processConcurrently(List.of(1, 2), value -> {
                    tasksStarted.countDown();
                    try {
                        waitForever.await();
                    } catch (InterruptedException exception) {
                        workerInterrupted.countDown();
                        throw exception;
                    }
                    return value;
                }, executor);
            } catch (InterruptedException exception) {
                interruption.set(exception);
                callerInterruptFlag.set(Thread.currentThread().isInterrupted());
            }
        });
        try {
            caller.start();
            assertTrue(tasksStarted.await(5, TimeUnit.SECONDS));
            caller.interrupt();
            caller.join(5000);
            assertTrue(!caller.isAlive());
            assertTrue(interruption.get() != null);
            assertTrue(callerInterruptFlag.get());
            assertTrue(workerInterrupted.await(5, TimeUnit.SECONDS));
        } finally {
            waitForever.countDown();
            caller.interrupt();
            caller.join(5000);
            executor.shutdownNow();
        }
    }
@Test
        void rejectsNullArguments() throws Exception {
            assertEquals("inputs",
                    assertThrows(NullPointerException.class,
                            () -> processor.processSequentially(null, x -> x))
                            .getMessage());

            assertEquals("function",
                    assertThrows(NullPointerException.class,
                            () -> processor.processSequentially(List.of(1), null))
                            .getMessage());

            ExecutorService executor = Executors.newSingleThreadExecutor();
            try {
                assertEquals("executor",
                        assertThrows(NullPointerException.class,
                                () -> processor.processConcurrently(List.of(1), x -> x, null))
                                .getMessage());
            } finally {
                executor.shutdownNow();
            }
        }
    }
