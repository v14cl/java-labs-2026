package edu.java2026.lab07;

import edu.java2026.lab01.PrimeSearch;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LambdaPrimeSearchTest {
    @Test void solvesVariantSix() {
        assertEquals(7, LambdaPrimeSearch.find(10));
        assertEquals(31, LambdaPrimeSearch.find(100));
        assertEquals(127, LambdaPrimeSearch.find(200));
    }
    @Test void resolvesTiesBySmallestPrime() {
        assertEquals(2, LambdaPrimeSearch.find(2));
        assertEquals(3, LambdaPrimeSearch.find(6));
        assertEquals(7, LambdaPrimeSearch.find(13));
    }
    @Test void agreesWithLoopBasedLabOne() {
        for (int n = 2; n <= 300; n++) assertEquals(PrimeSearch.find(n), LambdaPrimeSearch.find(n), "n=" + n);
    }
    @Test void rejectsLimitsWithoutPrimes() {
        for (int n : new int[]{Integer.MIN_VALUE, -1, 0, 1})
            assertThrows(IllegalArgumentException.class, () -> LambdaPrimeSearch.find(n));
    }
}
