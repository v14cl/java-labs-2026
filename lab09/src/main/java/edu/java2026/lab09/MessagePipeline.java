package edu.java2026.lab09;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public final class MessagePipeline {
    private MessagePipeline() {}

    /** Five daemon producers, two daemon translators; the caller consumes exactly count messages. */
    public static void run(int count, Consumer<String> output) throws InterruptedException {
        if (count <= 0) throw new IllegalArgumentException("Message count must be positive");
        Objects.requireNonNull(output);
        RingBuffer<String> first = new RingBuffer<>(10);
        RingBuffer<String> second = new RingBuffer<>(10);
        List<Thread> workers = new ArrayList<>();
        try {
            for (int id = 1; id <= 5; id++) {
                int producer = id;
                workers.add(Thread.ofPlatform().daemon(true).name("producer-" + id).start(() -> {
                    try {
                        for (long message = 1; !Thread.currentThread().isInterrupted(); message++)
                            first.put("Потік № " + producer + " згенерував повідомлення " + message);
                    } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
                }));
            }
            for (int id = 6; id <= 7; id++) {
                int translator = id;
                workers.add(Thread.ofPlatform().daemon(true).name("translator-" + id).start(() -> {
                    try {
                        while (!Thread.currentThread().isInterrupted())
                            second.put("Потік № " + translator + " переклав повідомлення [" + first.take() + "]");
                    } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
                }));
            }
            for (int i = 0; i < count; i++) output.accept(second.take());
        } finally {
            workers.forEach(Thread::interrupt);
            boolean interrupted = false;
            for (Thread worker : workers) {
                while (worker.isAlive()) {
                    try { worker.join(); }
                    catch (InterruptedException ex) { interrupted = true; }
                }
            }
            if (interrupted) Thread.currentThread().interrupt();
        }
    }
}
