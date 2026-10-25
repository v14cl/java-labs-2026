package edu.java2026.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.*;

public final class ParallelMonteCarloPi {
    public static final long ITERATIONS = 1_000_000_000L;
    public static final long SEED = 2026L;
    private ParallelMonteCarloPi() {}

    public record Result(long hits, long iterations, int threads, long elapsedNanos) {
        public double pi() { return 4.0 * hits / iterations; }
    }

    public static Result estimate(long iterations, int threads, long seed) throws InterruptedException, ExecutionException {
        if (iterations <= 0) throw new IllegalArgumentException("Iterations must be positive");
        if (threads <= 0 || threads > 256) throw new IllegalArgumentException("Threads must be 1..256");
        long started = System.nanoTime();
        long hits = 0;
        try (ExecutorService executor = Executors.newFixedThreadPool(threads)) {
            List<Future<Long>> futures = new ArrayList<>();
            long offset = 0;
            for (int worker = 0; worker < threads; worker++) {
                long count = iterations / threads + (worker < iterations % threads ? 1 : 0);
                long start = offset;
                offset += count;
                futures.add(executor.submit(() -> countHits(start, count, seed)));
            }
            try {
                for (Future<Long> future : futures) hits += future.get();
            } catch (InterruptedException | ExecutionException ex) {
                futures.forEach(future -> future.cancel(true));
                throw ex;
            }
        }
        return new Result(hits, iterations, threads, System.nanoTime() - started);
    }

    private static long countHits(long start, long count, long seed) throws InterruptedException {
        long hits = 0;
        for (long i = start, end = start + count; i < end; i++) {
            if ((i & 0x3fff) == 0 && Thread.currentThread().isInterrupted()) throw new InterruptedException();
            double x = randomUnit(seed + 0x9E3779B97F4A7C15L * (2 * i + 1));
            double y = randomUnit(seed + 0x9E3779B97F4A7C15L * (2 * i + 2));
            if (x * x + y * y <= 1.0) hits++;
        }
        return hits;
    }

    // SplitMix64 mixing indexed by sample number: identical points for any thread count.
    private static double randomUnit(long value) {
        value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
        value ^= value >>> 31;
        return (value >>> 11) * 0x1.0p-53;
    }

    public static void main(String[] args) {
        try {
            if (args.length != 1) throw new IllegalArgumentException("Usage: ParallelMonteCarloPi <threads 1..256>");
            Result result = estimate(ITERATIONS, Integer.parseInt(args[0]), SEED);
            System.out.printf(Locale.US, "PI is %.8f%nTHREADS %d%nITERATIONS %,d%nTIME %.2fms%n",
                    result.pi(), result.threads(), result.iterations(), result.elapsedNanos() / 1_000_000.0);
        } catch (IllegalArgumentException ex) { System.err.println(ex.getMessage()); }
        catch (InterruptedException ex) { Thread.currentThread().interrupt(); System.err.println("Interrupted"); }
        catch (ExecutionException ex) { throw new IllegalStateException("Worker failed", ex.getCause()); }
    }
}
