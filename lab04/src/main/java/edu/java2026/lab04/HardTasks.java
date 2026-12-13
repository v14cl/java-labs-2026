package edu.java2026.lab04;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

final class HardTasks {
    private HardTasks() {}

    static void run() {
        showList(new MyArrayList<>());
        showList(new MyLinkedList<>());

        MyLinkedHashSet<Number> set = new MyLinkedHashSet<>();
        set.addAll(List.of(3, 1, 3));
        set.add(2.5);
        System.out.println("MyLinkedHashSet<Number>: " + set);

        AtomicLong time = new AtomicLong();
        Duration ttl = Duration.ofSeconds(1);
        Cache<String, Integer> cache = new Cache<>(2, ttl, time::get);
        cache.put("first", 1);
        cache.put("second", 2);
        Integer hit = cache.get("first");
        System.out.println("Cache<String, Integer> hit: " + hit);
        cache.put("third", 3);
        System.out.println("Second entry after LRU eviction: " + cache.get("second"));
        time.addAndGet(ttl.toNanos());
        System.out.println("First entry after expiration: " + cache.get("first"));
    }

    private static void showList(MyList<Number> numbers) {
        List<Integer> integers = List.of(1, 2, 3);
        List<Double> decimals = List.of(1.5, 2.5);
        numbers.addAll(integers);
        numbers.addAll(1, decimals);
        Number first = numbers.get(0);
        System.out.println(numbers.getClass().getSimpleName() + "<Number>: " + Arrays.toString(numbers.toArray()));
        System.out.println("First value as a Number: " + first);
    }
}
