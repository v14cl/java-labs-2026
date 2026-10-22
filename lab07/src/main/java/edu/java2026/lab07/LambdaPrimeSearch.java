package edu.java2026.lab07;

import java.util.Comparator;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;

/** Simple variant 6 for list number 16, implemented with lambdas and streams. */
public final class LambdaPrimeSearch {
    private LambdaPrimeSearch() {}

    public static int find(int limit) {
        if (limit < 2) throw new IllegalArgumentException("n must be at least 2");
        IntPredicate prime = number -> number >= 2 && IntStream.iterate(2, d -> d <= number / d, d -> d + 1)
                .noneMatch(divisor -> number % divisor == 0);
        Comparator<Integer> preference = Comparator.comparingInt((Integer number) -> Integer.bitCount(number))
                .thenComparing(Comparator.reverseOrder());
        return IntStream.rangeClosed(2, limit).filter(prime).boxed().max(preference).orElseThrow();
    }
}
