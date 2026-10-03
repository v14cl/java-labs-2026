package edu.java2026.lab01;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PrimeSearchTest {
    @Test void findsPrimeWithMostOnes() {
        assertEquals(7, PrimeSearch.find(10));
        assertEquals(31, PrimeSearch.find(100));
        assertEquals(127, PrimeSearch.find(200));
    }
    @Test void handlesSmallLimitsAndTies() {
        assertEquals(2, PrimeSearch.find(2));
        assertEquals(3, PrimeSearch.find(6));
        assertEquals(7, PrimeSearch.find(13));
    }
    @Test void rejectsLimitsWithoutPrimes() {
        for (int n : new int[]{Integer.MIN_VALUE, -1, 0, 1})
            assertThrows(IllegalArgumentException.class, () -> PrimeSearch.find(n));
    }
    @Test void primalityAndBitCounting() {
        assertFalse(PrimeSearch.isPrime(1)); assertFalse(PrimeSearch.isPrime(49));
        assertTrue(PrimeSearch.isPrime(97)); assertTrue(PrimeSearch.isPrime(Integer.MAX_VALUE));
        assertEquals(0, PrimeSearch.countBinaryOnes(0)); assertEquals(31, PrimeSearch.countBinaryOnes(Integer.MAX_VALUE));
    }
    @Test void matchesIndependentEnumeration() {
        for (int n = 2; n <= 300; n++) {
            int best = 2;
            for (int candidate = 2; candidate <= n; candidate++) {
                int divisors = 0;
                for (int d = 1; d <= candidate; d++) if (candidate % d == 0) divisors++;
                if (divisors == 2 && Integer.bitCount(candidate) > Integer.bitCount(best)) best = candidate;
            }
            assertEquals(best, PrimeSearch.find(n), "n=" + n);
        }
    }
}
