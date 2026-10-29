package edu.java2026.lab09;

import java.util.Objects;

public final class Bank {
    /** Returns false for insufficient funds. All validation precedes balance changes. */
    public boolean transfer(Account from, Account to, int amount) {
        Objects.requireNonNull(from); Objects.requireNonNull(to);
        if (amount <= 0) throw new IllegalArgumentException("Transfer amount must be positive");
        Account first = from.lockOrder < to.lockOrder ? from : to;
        Account second = from.lockOrder < to.lockOrder ? to : from;
        first.lock.lock();
        try {
            second.lock.lock();
            try {
                if (from.balance < amount) return false;
                if (from == to) return true;
                long creditedBalance = Math.addExact(to.balance, amount);
                from.balance -= amount;
                to.balance = creditedBalance;
                return true;
            } finally { second.lock.unlock(); }
        } finally { first.lock.unlock(); }
    }
}
