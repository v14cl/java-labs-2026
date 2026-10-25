package edu.java2026.lab08;

import java.util.Random;
import java.util.Objects;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

/** Middle task 1: exactly one million random integers in [0, 100]. */
public final class ForkJoinArraySum {
    private ForkJoinArraySum() {}

    public static long sum(int[] values, int parallelism) {
        Objects.requireNonNull(values);
        if (parallelism <= 0 || parallelism > 256) throw new IllegalArgumentException("Parallelism must be 1..256");
        try (ForkJoinPool pool = new ForkJoinPool(parallelism)) {
            return pool.invoke(new SumTask(values, 0, values.length));
        }
    }

    private static final class SumTask extends RecursiveTask<Long> {
        private final int[] values;
        private final int from, to;
        SumTask(int[] values, int from, int to) { this.values = values; this.from = from; this.to = to; }
        @Override protected Long compute() {
            if (to - from < 20) {
                long total = 0;
                for (int i = from; i < to; i++) total += values[i];
                return total;
            }
            int middle = from + (to - from) / 2;
            SumTask left = new SumTask(values, from, middle);
            SumTask right = new SumTask(values, middle, to);
            left.fork();
            return right.compute() + left.join();
        }
    }

    public static void main(String[] args) {
        int[] values = new Random(2026).ints(1_000_000, 0, 101).toArray();
        int threads = Math.min(256, Runtime.getRuntime().availableProcessors());
        System.out.println("ELEMENTS " + values.length);
        System.out.println("SUM " + sum(values, threads));
    }
}
