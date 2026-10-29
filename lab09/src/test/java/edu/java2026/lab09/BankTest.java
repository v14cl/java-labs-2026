package edu.java2026.lab09;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(20)
class BankTest {
    @Test void transfersAtomicallyAndRejectsInsufficientFunds() {
        Account from = new Account(100), to = new Account(20); Bank bank = new Bank();
        assertTrue(bank.transfer(from, to, 40));
        assertEquals(60, from.getBalance()); assertEquals(60, to.getBalance());
        assertFalse(bank.transfer(from, to, 61));
        assertEquals(60, from.getBalance()); assertEquals(60, to.getBalance());
    }
    @Test void handlesSelfTransfersAndInvalidAmounts() {
        Account account = new Account(100); Bank bank = new Bank();
        assertTrue(bank.transfer(account, account, 100)); assertEquals(100, account.getBalance());
        assertFalse(bank.transfer(account, account, 101));
        assertThrows(IllegalArgumentException.class, () -> bank.transfer(account, account, 0));
        assertThrows(IllegalArgumentException.class, () -> bank.transfer(account, account, -1));
        assertThrows(IllegalArgumentException.class, () -> new Account(-1));
    }
    @Test void overflowCannotPartiallyDebitSender() {
        Account from = new Account(100), to = new Account(Long.MAX_VALUE);
        assertThrows(ArithmeticException.class, () -> new Bank().transfer(from, to, 1));
        assertEquals(100, from.getBalance()); assertEquals(Long.MAX_VALUE, to.getBalance());
    }
    @Test void thousandsOfConcurrentThreadsPreserveMoney() throws Exception {
        var result = BankSimulation.run(100, 3_000, 50, 2026);
        assertEquals(result.before(), result.after()); assertTrue(result.minimumBalance() >= 0);
        assertEquals(150_000, result.attempts()); assertTrue(result.successfulTransfers() > 0);
        assertTrue(result.successfulTransfers() <= result.attempts());
    }
    @Test void oppositeTransfersCannotDeadlock() throws Exception {
        Account a = new Account(1000), b = new Account(1000); Bank bank = new Bank();
        try (var executor = java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor()) {
            var first = executor.submit(() -> { for (int i = 0; i < 10_000; i++) bank.transfer(a, b, 1); });
            var second = executor.submit(() -> { for (int i = 0; i < 10_000; i++) bank.transfer(b, a, 1); });
            first.get(10, java.util.concurrent.TimeUnit.SECONDS); second.get(10, java.util.concurrent.TimeUnit.SECONDS);
        }
        assertEquals(2000, a.getBalance() + b.getBalance());
    }
}
