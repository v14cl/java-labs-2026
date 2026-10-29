package edu.java2026.lab09;

import java.util.Objects;

/** Bounded linked ring. One spare node distinguishes an empty ring from a full ring. */
public final class RingBuffer<T> {
    private static final class Node<E> {
        E value;
        Node<E> next;
    }
    private final int capacity;
    private Node<T> head;
    private Node<T> tail;
    private int size;

    public RingBuffer(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be positive");
        this.capacity = capacity;
        head = new Node<>();
        Node<T> last = head;
        for (int i = 0; i < capacity; i++) { last.next = new Node<>(); last = last.next; }
        last.next = head;
        tail = head;
    }

    public synchronized void put(T value) throws InterruptedException {
        Objects.requireNonNull(value);
        while (tail.next == head) wait();
        tail.value = value;
        tail = tail.next;
        size++;
        notifyAll();
    }

    public synchronized T take() throws InterruptedException {
        while (head == tail) wait();
        T value = head.value;
        head.value = null;
        head = head.next;
        size--;
        notifyAll();
        return value;
    }

    public int capacity() { return capacity; }
    public synchronized int size() { return size; }
}
