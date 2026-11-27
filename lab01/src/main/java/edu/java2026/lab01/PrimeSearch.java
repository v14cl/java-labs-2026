package edu.java2026.lab01;

public final class PrimeSearch {
    private PrimeSearch() {}

    public static boolean isPrime(int number) {
        if (number < 2) return false;
        for (int divisor = 2; divisor <= number / divisor; divisor++) {
            if (number % divisor == 0) return false;
        }
        return true;
    }

    public static int countBinaryOnes(int number) {
        if (number < 0) throw new IllegalArgumentException("Number must not be negative");
        int count = 0;
        while (number > 0) { count += number % 2; number /= 2; }
        return count;
    }

    public static int find(int limit) {
        if (limit < 2) throw new IllegalArgumentException("n must be at least 2");
        int best = 2;
        int bestCount = 1;
        for (int candidate = 3; candidate <= limit; candidate += 2) {
            if (isPrime(candidate)) {
                int count = countBinaryOnes(candidate);
                if (count > bestCount) { best = candidate; bestCount = count; }
            }
            if (candidate > limit - 2) break;
        }
        return best;
    }
}
