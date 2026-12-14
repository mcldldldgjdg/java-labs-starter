package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Подготовительное задание: три Callable в пуле из двух потоков. */
public final class CallablePreparation {
    private CallablePreparation() {
    }

    public static List<Integer> run() throws InterruptedException, ExecutionException {
        Callable<Integer> first = () -> 10;
        Callable<Integer> second = () -> 20;
        Callable<Integer> third = () -> 30;
        List<Callable<Integer>> tasks = List.of(first, second, third);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<Future<Integer>> futures = new ArrayList<>();
            for (Callable<Integer> task : tasks) {
                futures.add(executor.submit(task));
            }

            List<Integer> result = new ArrayList<>();
            for (Future<Integer> future : futures) {
                result.add(future.get());
            }
            return result;
        } finally {
            executor.shutdown();
        }
    }
}
