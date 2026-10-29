package edu.java2026.lab09;

import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
class RingBufferTest {
    @Test void wrapsAroundWithoutChangingFifoOrder() throws Exception {
        RingBuffer<Integer> buffer = new RingBuffer<>(2);
        for (int i = 0; i < 100; i += 2) {
            buffer.put(i); buffer.put(i + 1); assertEquals(2, buffer.size());
            assertEquals(i, buffer.take()); assertEquals(i + 1, buffer.take()); assertEquals(0, buffer.size());
        }
        assertEquals(2, buffer.capacity());
    }
    @Test void consumerWaitsUntilAValueExists() throws Exception {
        RingBuffer<Integer> buffer = new RingBuffer<>(1);
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<Integer> read = executor.submit(buffer::take);
            try {
                assertThrows(TimeoutException.class, () -> read.get(100, TimeUnit.MILLISECONDS));
                buffer.put(42); assertEquals(42, read.get(2, TimeUnit.SECONDS));
            } finally { read.cancel(true); }
        }
    }
    @Test void producerWaitsUntilSpaceExists() throws Exception {
        RingBuffer<Integer> buffer = new RingBuffer<>(1); buffer.put(1);
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<?> write = executor.submit(() -> { buffer.put(2); return null; });
            try {
                assertThrows(TimeoutException.class, () -> write.get(100, TimeUnit.MILLISECONDS));
                assertEquals(1, buffer.take()); write.get(2, TimeUnit.SECONDS); assertEquals(2, buffer.take());
            } finally { write.cancel(true); }
        }
    }
    @Test void waitingOperationsCanBeInterrupted() throws Exception {
        RingBuffer<Integer> empty = new RingBuffer<>(1), full = new RingBuffer<>(1); full.put(1);
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            CountDownLatch entered = new CountDownLatch(2);
            Future<?> reader = executor.submit(() -> { entered.countDown(); assertThrows(InterruptedException.class, empty::take); });
            Future<?> writer = executor.submit(() -> { entered.countDown(); assertThrows(InterruptedException.class, () -> full.put(2)); });
            assertTrue(entered.await(2, TimeUnit.SECONDS));
            executor.shutdownNow();
            reader.get(2, TimeUnit.SECONDS); writer.get(2, TimeUnit.SECONDS);
        }
    }
    @Test void multipleProducersAndConsumersLoseNoMessages() throws Exception {
        RingBuffer<Integer> buffer = new RingBuffer<>(7);
        Set<Integer> received = ConcurrentHashMap.newKeySet();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<?>> futures = new ArrayList<>();
            try {
                for (int producer = 0; producer < 5; producer++) {
                    int id = producer;
                    futures.add(executor.submit(() -> { for (int i = 0; i < 1000; i++) buffer.put(id * 1000 + i); return null; }));
                }
                for (int consumer = 0; consumer < 2; consumer++) {
                    futures.add(executor.submit(() -> {
                        for (int i = 0; i < 2500; i++) assertTrue(received.add(buffer.take()), "Duplicate message");
                        return null;
                    }));
                }
                for (Future<?> future : futures) future.get(10, TimeUnit.SECONDS);
            } finally { futures.forEach(future -> future.cancel(true)); }
        }
        assertEquals(5000, received.size()); assertEquals(0, buffer.size());
    }
    @Test void validatesCapacityAndNulls() {
        assertThrows(IllegalArgumentException.class, () -> new RingBuffer<>(0));
        assertThrows(NullPointerException.class, () -> new RingBuffer<>(1).put(null));
    }
}
