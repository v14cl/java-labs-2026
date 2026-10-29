package edu.java2026.lab09;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

public final class Account {
    private static final AtomicLong NEXT_ID = new AtomicLong();
    final long lockOrder = NEXT_ID.getAndIncrement();
    final ReentrantLock lock = new ReentrantLock();
    long balance;

    public Account(long initialBalance) {
        if (initialBalance < 0) throw new IllegalArgumentException("Initial balance cannot be negative");
        balance = initialBalance;
    }

    public long getBalance() {
        lock.lock();
        try { return balance; }
        finally { lock.unlock(); }
    }
}
