package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BatchProcessorTest {

    private final DatasetChunkProcessor chunkProcessor = new DatasetChunkProcessor();

    @Test
    void handlesEmptyInput() throws InterruptedException {
        BatchProcessor<double[], ArrayStats> processor = new BatchProcessor<>();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<ArrayStats>> seq = processor.processSequentially(List.of(), chunkProcessor::compute);
            List<TaskResult<ArrayStats>> conc = processor.processConcurrently(List.of(), chunkProcessor::compute, executor);

            assertTrue(seq.isEmpty());
            assertTrue(conc.isEmpty());
        } finally {
            executor.shutdown();
        }
        assertTrue(executor.isShutdown());
    }

    @Test
    void processesMultipleChunksSequentiallyAndConcurrently() throws InterruptedException {
        BatchProcessor<double[], ArrayStats> processor = new BatchProcessor<>();
        List<double[]> chunks = List.of(
                new double[]{1.0, 2.0, 3.0},
                new double[]{10.0, 20.0},
                new double[]{4.0, 6.0, 8.0, 10.0}
        );

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<ArrayStats>> seq = processor.processSequentially(chunks, chunkProcessor::compute);
            List<TaskResult<ArrayStats>> conc = processor.processConcurrently(chunks, chunkProcessor::compute, executor);

            assertFalse(executor.isShutdown());
            assertEquals(3, seq.size());
            assertEquals(3, conc.size());

            for (List<TaskResult<ArrayStats>> results : List.of(seq, conc)) {
                assertTrue(results.get(0).isSuccess());
                assertEquals(0, results.get(0).index());
                assertEquals(new ArrayStats(6.0, 2.0), results.get(0).value());

                assertTrue(results.get(1).isSuccess());
                assertEquals(1, results.get(1).index());
                assertEquals(new ArrayStats(30.0, 15.0), results.get(1).value());

                assertTrue(results.get(2).isSuccess());
                assertEquals(2, results.get(2).index());
                assertEquals(new ArrayStats(28.0, 7.0), results.get(2).value());
            }
        } finally {
            executor.shutdown();
        }
        assertTrue(executor.isShutdown());
    }

    @Test
    void preservesOrderWhenTasksFinishOutOfOrder() throws InterruptedException {
        BatchProcessor<Integer, String> processor = new BatchProcessor<>();
        CountDownLatch secondFinished = new CountDownLatch(1);
        List<Integer> inputs = List.of(1, 2, 3);

        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            List<TaskResult<String>> results = processor.processConcurrently(
                    inputs,
                    value -> {
                        if (value == 1) {
                            secondFinished.await();
                        } else if (value == 2) {
                            secondFinished.countDown();
                        }
                        return "item-" + value;
                    },
                    executor
            );

            assertEquals(3, results.size());
            assertEquals("item-1", results.get(0).value());
            assertEquals("item-2", results.get(1).value());
            assertEquals("item-3", results.get(2).value());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void isolatesSingleTaskFailureWithoutLosingOtherResults() throws InterruptedException {
        BatchProcessor<double[], ArrayStats> processor = new BatchProcessor<>();
        List<double[]> chunks = List.of(
                new double[]{2.0, 4.0},
                new double[]{},
                new double[]{10.0, 20.0, 30.0}
        );

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<ArrayStats>> results = processor.processConcurrently(
                    chunks,
                    chunkProcessor::compute,
                    executor
            );

            assertEquals(3, results.size());

            assertTrue(results.get(0).isSuccess());
            assertEquals(new ArrayStats(6.0, 3.0), results.get(0).value());

            assertFalse(results.get(1).isSuccess());
            assertEquals(1, results.get(1).index());
            assertInstanceOf(IllegalArgumentException.class, results.get(1).error());

            assertTrue(results.get(2).isSuccess());
            assertEquals(new ArrayStats(60.0, 20.0), results.get(2).value());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void doesNotMutateInputList() throws InterruptedException {
        BatchProcessor<double[], ArrayStats> processor = new BatchProcessor<>();
        List<double[]> mutableInputs = new ArrayList<>(List.of(
                new double[]{1.0, 3.0},
                new double[]{5.0, 7.0}
        ));
        List<double[]> snapshot = List.copyOf(mutableInputs);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processSequentially(mutableInputs, chunkProcessor::compute);
            processor.processConcurrently(mutableInputs, chunkProcessor::compute, executor);
        } finally {
            executor.shutdown();
        }

        assertEquals(snapshot, mutableInputs);
    }
}
