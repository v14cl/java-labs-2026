package edu.java2026.lab02;

import java.util.Arrays;
import java.util.Objects;
import java.util.RandomAccess;

public final class MyArrayList implements MyList, RandomAccess {
    private Object[] elements = new Object[8];
    private int size;

    @Override
    public void add(Object element) {
        add(size, element);
    }

    @Override
    public void add(int index, Object element) {
        makeRoom(index, 1);
        elements[index] = element;
    }

    @Override
    public void addAll(Object[] elements) {
        addAll(size, elements);
    }

    @Override
    public void addAll(int index, Object[] elements) {
        makeRoom(index, elements.length);
        System.arraycopy(elements, 0, this.elements, index, elements.length);
    }

    private void makeRoom(int index, int count) {
        Objects.checkIndex(index, size + 1);
        int newSize = Math.addExact(size, count);
        if (newSize > elements.length) {
            int grown = elements.length + elements.length / 2;
            elements = Arrays.copyOf(elements, Math.max(newSize, grown));
        }
        System.arraycopy(elements, index, elements, index + count, size - index);
        size = newSize;
    }

    @Override
    public Object get(int index) {
        return elements[Objects.checkIndex(index, size)];
    }

    @Override
    public Object remove(int index) {
        Object removed = get(index);
        System.arraycopy(elements, index + 1, elements, index, size - index - 1);
        elements[--size] = null;
        return removed;
    }

    @Override
    public void set(int index, Object element) {
        elements[Objects.checkIndex(index, size)] = element;
    }

    @Override
    public int indexOf(Object element) {
        for (int index = 0; index < size; index++) {
            if (Objects.equals(element, elements[index])) {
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
        return Arrays.copyOf(elements, size);
    }
}
