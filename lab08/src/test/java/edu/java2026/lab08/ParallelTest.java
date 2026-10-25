package edu.java2026.lab08;

import java.util.Arrays;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
class ParallelTest {
    @Test void piIsReproducibleAcrossThreadCountsAndUnevenPartitions() throws Exception {
        long expected = ParallelMonteCarloPi.estimate(100_003, 1, 2026).hits();
        for (int threads : new int[]{2, 3, 8}) {
            var result = ParallelMonteCarloPi.estimate(100_003, threads, 2026);
            assertEquals(expected, result.hits()); assertEquals(100_003, result.iterations());
            assertEquals(threads, result.threads()); assertTrue(result.elapsedNanos() >= 0);
        }
    }
    @Test void estimatesPiWithinExpectedTolerance() throws Exception {
        assertEquals(Math.PI, ParallelMonteCarloPi.estimate(500_000, 4, 2026).pi(), 0.015);
    }
    @Test void handlesMoreWorkersThanSamples() throws Exception {
        assertEquals(ParallelMonteCarloPi.estimate(3, 1, 42).hits(), ParallelMonteCarloPi.estimate(3, 8, 42).hits());
    }
    @Test void rejectsInvalidMonteCarloArguments() {
        assertThrows(IllegalArgumentException.class, () -> ParallelMonteCarloPi.estimate(0, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> ParallelMonteCarloPi.estimate(10, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> ParallelMonteCarloPi.estimate(10, 257, 1));
    }
    @Test void forkJoinMatchesSequentialSumAtSplitBoundaries() {
        for (int size : new int[]{0, 1, 19, 20, 21, 39, 40, 1000}) {
            int[] values = new Random(2026).ints(size, -100, 101).toArray();
            assertEquals(Arrays.stream(values).asLongStream().sum(), ForkJoinArraySum.sum(values, 3));
        }
    }
    @Test void sumsMillionElementsUsingLongAccumulator() {
        int[] values = new Random(2026).ints(1_000_000, 0, 101).toArray();
        assertEquals(Arrays.stream(values).asLongStream().sum(), ForkJoinArraySum.sum(values, 4));
        assertEquals(2L * Integer.MAX_VALUE, ForkJoinArraySum.sum(new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE}, 2));
        assertThrows(IllegalArgumentException.class, () -> ForkJoinArraySum.sum(values, 0));
    }
}
