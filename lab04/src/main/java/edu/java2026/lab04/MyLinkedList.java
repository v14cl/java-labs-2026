package edu.java2026.lab04;

import java.util.Arrays;
import java.util.Collection;
import java.util.Objects;

public final class MyLinkedList<E> implements MyList<E> {
    private final Node<E> head = new Node<>(null);
    private Node<E> tail = head;
    private int size;

    @Override
    public void add(E element) {
        add(size, element);
    }

    @Override
    public void add(int index, E element) {
        Node<E> previous = nodeBefore(index);
        Node<E> added = new Node<>(element);
        insert(previous, added, added, 1);
    }

    @Override
    public void addAll(E[] elements) {
        addAll(size, elements);
    }

    @Override
    public void addAll(int index, E[] elements) {
        addAll(index, Arrays.asList(elements));
    }

    @Override
    public void addAll(Collection<? extends E> elements) {
        addAll(size, elements);
    }

    @Override
    public void addAll(int index, Collection<? extends E> elements) {
        Node<E> previous = nodeBefore(index);
        Node<E> batch = new Node<>(null);
        Node<E> last = batch;
        int count = 0;
        for (E element : elements) {
            last.next = new Node<>(element);
            last = last.next;
            count++;
        }
        if (batch.next != null) {
            insert(previous, batch.next, last, count);
        }
    }

    private void insert(Node<E> previous, Node<E> first, Node<E> last, int count) {
        last.next = previous.next;
        previous.next = first;
        if (tail == previous) {
            tail = last;
        }
        size += count;
    }

    @Override
    public E get(int index) {
        return nodeBefore(Objects.checkIndex(index, size)).next.value;
    }

    @Override
    public E remove(int index) {
        Node<E> previous = nodeBefore(Objects.checkIndex(index, size));
        Node<E> removed = previous.next;
        previous.next = removed.next;
        if (tail == removed) {
            tail = previous;
        }
        size--;
        return removed.value;
    }

    @Override
    public void set(int index, E element) {
        nodeBefore(Objects.checkIndex(index, size)).next.value = element;
    }

    @Override
    public int indexOf(Object element) {
        Node<E> node = head.next;
        for (int index = 0; node != null; index++, node = node.next) {
            if (Objects.equals(element, node.value)) {
                return index;
            }
        }
        return -1;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public Object[] toArray() {
        Object[] elements = new Object[size];
        int index = 0;
        for (Node<E> node = head.next; node != null; node = node.next) {
            elements[index++] = node.value;
        }
        return elements;
    }

    private Node<E> nodeBefore(int index) {
        Objects.checkIndex(index, size + 1);
        if (index == size) {
            return tail;
        }
        Node<E> node = head;
        for (int position = 0; position < index; position++) {
            node = node.next;
        }
        return node;
    }

    private static final class Node<E> {
        private E value;
        private Node<E> next;

        Node(E value) {
            this.value = value;
        }
    }
}
