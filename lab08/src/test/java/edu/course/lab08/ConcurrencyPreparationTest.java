package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConcurrencyPreparationTest {

    @Test
    void collectsResultsInSubmissionOrder() throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        List<Integer> results = new ArrayList<>();
        try {
            List<Callable<Integer>> tasks = List.of(
                    () -> 10,
                    () -> 20,
                    () -> 30
            );

            List<Future<Integer>> futures = new ArrayList<>();
            for (Callable<Integer> task : tasks) {
                futures.add(executor.submit(task));
            }

            for (Future<Integer> future : futures) {
                results.add(future.get());
            }
        } finally {
            executor.shutdown();
        }

        assertEquals(List.of(10, 20, 30), results);
        assertTrue(executor.isShutdown());
    }
}