package edu.java2026.lab02;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.function.LongSupplier;

public final class Cache {
    private final LinkedHashMap<Object, Entry> entries = new LinkedHashMap<>(16, 0.75f, true);
    private final int maxSize;
    private final long ttlNanos;
    private final LongSupplier clock;

    public Cache(int maxSize, Duration ttl) {
        this(maxSize, ttl, System::nanoTime);
    }

    Cache(int maxSize, Duration ttl, LongSupplier clock) {
        if (maxSize <= 0) {
            throw new IllegalArgumentException("Cache size must be positive");
        }
        if (ttl.isNegative() || ttl.isZero()) {
            throw new IllegalArgumentException("Cache entry lifetime must be positive");
        }
        this.maxSize = maxSize;
        this.ttlNanos = ttl.toNanos();
        this.clock = Objects.requireNonNull(clock);
    }

    public void put(Object key, Object value) {
        Objects.requireNonNull(key, "Cache key cannot be null");
        Objects.requireNonNull(value, "Cache value cannot be null");
        long now = clock.getAsLong();
        removeExpired(now);
        entries.put(key, new Entry(value, now));
        if (entries.size() > maxSize) {
            entries.pollFirstEntry();
        }
    }

    public Object get(Object key) {
        Entry entry = entries.get(Objects.requireNonNull(key, "Cache key cannot be null"));
        if (entry == null) {
            return null;
        }
        if (isExpired(entry, clock.getAsLong())) {
            entries.remove(key);
            return null;
        }
        return entry.value();
    }

    public Object remove(Object key) {
        Entry entry = entries.remove(Objects.requireNonNull(key, "Cache key cannot be null"));
        return entry == null || isExpired(entry, clock.getAsLong()) ? null : entry.value();
    }

    public int size() {
        removeExpired(clock.getAsLong());
        return entries.size();
    }

    private void removeExpired(long now) {
        entries.values().removeIf(entry -> isExpired(entry, now));
    }

    private boolean isExpired(Entry entry, long now) {
        return now - entry.writtenAt() >= ttlNanos;
    }

    private record Entry(Object value, long writtenAt) {}
}
