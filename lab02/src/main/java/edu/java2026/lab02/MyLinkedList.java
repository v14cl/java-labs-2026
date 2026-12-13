package edu.java2026.lab02;

import java.util.Objects;

public final class MyLinkedList implements MyList {
    private final Node head = new Node(null);
    private Node tail = head;
    private int size;

    @Override
    public void add(Object element) {
        add(size, element);
    }

    @Override
    public void add(int index, Object element) {
        Node previous = nodeBefore(index);
        Node added = new Node(element);
        insert(previous, added, added, 1);
    }

    @Override
    public void addAll(Object[] elements) {
        addAll(size, elements);
    }

    @Override
    public void addAll(int index, Object[] elements) {
        Node previous = nodeBefore(index);
        Node batch = new Node(null);
        Node last = batch;
        for (Object element : elements) {
            last.next = new Node(element);
            last = last.next;
        }
        if (batch.next != null) {
            insert(previous, batch.next, last, elements.length);
        }
    }

    private void insert(Node previous, Node first, Node last, int count) {
        last.next = previous.next;
        previous.next = first;
        if (tail == previous) {
            tail = last;
        }
        size += count;
    }

    @Override
    public Object get(int index) {
        return nodeBefore(Objects.checkIndex(index, size)).next.value;
    }

    @Override
    public Object remove(int index) {
        Node previous = nodeBefore(Objects.checkIndex(index, size));
        Node removed = previous.next;
        previous.next = removed.next;
        if (tail == removed) {
            tail = previous;
        }
        size--;
        return removed.value;
    }

    @Override
    public void set(int index, Object element) {
        nodeBefore(Objects.checkIndex(index, size)).next.value = element;
    }

    @Override
    public int indexOf(Object element) {
        Node node = head.next;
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
        for (Node node = head.next; node != null; node = node.next) {
            elements[index++] = node.value;
        }
        return elements;
    }

    private Node nodeBefore(int index) {
        Objects.checkIndex(index, size + 1);
        if (index == size) {
            return tail;
        }
        Node node = head;
        for (int position = 0; position < index; position++) {
            node = node.next;
        }
        return node;
    }

    private static final class Node {
        private Object value;
        private Node next;

        Node(Object value) {
            this.value = value;
        }
    }
}
