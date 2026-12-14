package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/** Применяет функцию к каждому элементу без изменения входного списка. */
public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        Objects.requireNonNull(inputs, "inputs");
        Objects.requireNonNull(function, "function");

        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        for (int i = 0; i < inputs.size(); i++) {
            results.add(runOne(i, inputs.get(i), function));
        }
        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        Objects.requireNonNull(inputs, "inputs");
        Objects.requireNonNull(function, "function");
        Objects.requireNonNull(executor, "executor");

        // Future хранятся в порядке входных элементов, а не завершения задач.
        List<Future<TaskResult<R>>> futures = new ArrayList<>(inputs.size());
        try {
            for (int i = 0; i < inputs.size(); i++) {
                final int index = i;
                final T input = inputs.get(i);
                Callable<TaskResult<R>> task = () -> runOne(index, input, function);
                futures.add(executor.submit(task));
            }

            List<TaskResult<R>> results = new ArrayList<>(futures.size());
            for (int i = 0; i < futures.size(); i++) {
                try {
                    results.add(futures.get(i).get());
                } catch (ExecutionException exception) {
                    // Обычные исключения функции уже преобразованы в TaskResult.failure.
                    // Этот случай защищает от неожиданного сбоя самой Callable.
                    Throwable cause = exception.getCause();
                    if (cause instanceof Exception error) {
                        results.add(TaskResult.failure(i, error));
                    } else {
                        throw new IllegalStateException("Task failed with an Error", cause);
                    }
                }
            }
            return results;
        } catch (InterruptedException exception) {
            // Дополнительная часть: отменяем невыполненные задачи при interruption.
            for (Future<TaskResult<R>> future : futures) {
                future.cancel(true);
            }
            Thread.currentThread().interrupt();
            throw exception;
        } catch (RuntimeException exception) {
            // Если отправка задач в executor оборвалась, отменяем уже отправленные.
            for (Future<TaskResult<R>> future : futures) {
                future.cancel(true);
            }
            throw exception;
        }
        // shutdown() здесь намеренно нет: executor принадлежит вызывающему коду.
    }

    private TaskResult<R> runOne(int index, T input, TaskFunction<T, R> function) {
        try {
            return TaskResult.success(index, function.apply(input));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return TaskResult.failure(index, exception);
        } catch (Exception exception) {
            return TaskResult.failure(index, exception);
        }
    }
}
