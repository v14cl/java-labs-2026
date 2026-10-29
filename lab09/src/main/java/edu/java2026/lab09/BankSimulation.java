package edu.java2026.lab09;

import java.util.*;
import java.util.concurrent.*;

public final class BankSimulation {
    private BankSimulation() {}
    public record Result(long before, long after, long minimumBalance, int accounts, int threads,
                         long attempts, long successfulTransfers) {}

    public static Result run(int accountCount, int threadCount, int transfersPerThread, long seed)
            throws InterruptedException, ExecutionException {
        if (accountCount < 2 || threadCount <= 0 || transfersPerThread <= 0)
            throw new IllegalArgumentException("Need at least two accounts and positive thread/transfer counts");
        SplittableRandom initial = new SplittableRandom(seed);
        List<Account> accounts = new ArrayList<>();
        for (int i = 0; i < accountCount; i++) accounts.add(new Account(initial.nextInt(1_000, 10_001)));
        long before = accounts.stream().mapToLong(Account::getBalance).sum();
        Bank bank = new Bank();
        CountDownLatch start = new CountDownLatch(1);
        long successful = 0;
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Long>> futures = new ArrayList<>();
            for (int worker = 0; worker < threadCount; worker++) {
                long workerSeed = seed + worker + 1;
                futures.add(executor.submit(() -> {
                    SplittableRandom random = new SplittableRandom(workerSeed);
                    start.await();
                    long completed = 0;
                    for (int i = 0; i < transfersPerThread; i++) {
                        if (Thread.currentThread().isInterrupted()) throw new InterruptedException();
                        Account from = accounts.get(random.nextInt(accountCount));
                        Account to = accounts.get(random.nextInt(accountCount));
                        if (bank.transfer(from, to, random.nextInt(1, 501))) completed++;
                    }
                    return completed;
                }));
            }
            start.countDown();
            try {
                for (Future<Long> future : futures) successful += future.get();
            } catch (InterruptedException | ExecutionException ex) {
                futures.forEach(future -> future.cancel(true));
                throw ex;
            }
        }
        long after = accounts.stream().mapToLong(Account::getBalance).sum();
        long minimum = accounts.stream().mapToLong(Account::getBalance).min().orElseThrow();
        if (before != after || minimum < 0) throw new IllegalStateException("Bank invariant violated");
        return new Result(before, after, minimum, accountCount, threadCount,
                (long) threadCount * transfersPerThread, successful);
    }
}
