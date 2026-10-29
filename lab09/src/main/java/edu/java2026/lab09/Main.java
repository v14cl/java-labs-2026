package edu.java2026.lab09;

import java.util.concurrent.ExecutionException;

public final class Main {
    public static void main(String[] args) {
        try {
            BankSimulation.Result result = BankSimulation.run(100, 3_000, 100, 2026);
            System.out.printf("ACCOUNTS %d%nTHREADS %d (virtual)%nTRANSFERS %d%nSUCCESSFUL %d%nBEFORE %d%nAFTER %d%n",
                    result.accounts(), result.threads(), result.attempts(), result.successfulTransfers(), result.before(), result.after());
            System.out.println("Producer-consumer: 100 messages");
            MessagePipeline.run(100, System.out::println);
        } catch (InterruptedException ex) { Thread.currentThread().interrupt(); System.err.println("Interrupted"); }
        catch (ExecutionException ex) { throw new IllegalStateException("Bank worker failed", ex.getCause()); }
    }
}
