package edu.course.lab08;

public final class DatasetChunkProcessor {

    public ArrayStats compute(double[] chunk) {
        if (chunk == null) {
            throw new IllegalArgumentException("Dataset chunk cannot be null");
        }
        if (chunk.length == 0) {
            throw new IllegalArgumentException("Dataset chunk cannot be empty");
        }

        double sum = 0.0;
        for (double value : chunk) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Dataset chunk contains non-finite value: " + value);
            }
            sum += value;
        }
        return new ArrayStats(sum, sum / chunk.length);
    }
}
