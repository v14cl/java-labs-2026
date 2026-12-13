package edu.java2026.lab02;

import java.time.Duration;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicLong;

final class HardTasks {
    private HardTasks() {}

    static void run() {
        showList(new MyArrayList());
        showList(new MyLinkedList());

        MyLinkedHashSet set = new MyLinkedHashSet();
        set.add("B");
        set.add("A");
        System.out.println("Duplicate added: " + set.add("B"));
        System.out.println("MyLinkedHashSet: " + set);

        AtomicLong time = new AtomicLong();
        Duration ttl = Duration.ofSeconds(1);
        Cache cache = new Cache(2, ttl, time::get);
        cache.put("first", 1);
        cache.put("second", 2);
        System.out.println("Cache hit: " + cache.get("first"));
        cache.put("third", 3);
        System.out.println("Second entry after LRU eviction: " + cache.get("second"));
        time.addAndGet(ttl.toNanos());
        System.out.println("First entry after expiration: " + cache.get("first"));
    }

    private static void showList(MyList list) {
        list.add("first");
        list.addAll(new Object[]{3, "last"});
        list.add(1, 2);
        list.addAll(2, new Object[]{"inserted"});
        list.set(0, "start");
        Object removed = list.remove(3);
        System.out.println(list.getClass().getSimpleName() + ": " + Arrays.toString(list.toArray()));
        System.out.printf("First: %s, removed: %s, index of last: %d, size: %d%n",
                list.get(0), removed, list.indexOf("last"), list.size());
    }
}
