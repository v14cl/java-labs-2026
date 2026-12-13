package edu.java2026.lab04;

import java.util.Arrays;
import java.util.Collection;
import java.util.Objects;
import java.util.RandomAccess;

public final class MyArrayList<E> implements MyList<E>, RandomAccess {
    private Object[] elements = new Object[8];
    private int size;

    @Override
    public void add(E element) {
        add(size, element);
    }

    @Override
    public void add(int index, E element) {
        makeRoom(index, 1);
        elements[index] = element;
    }

    @Override
    public void addAll(E[] elements) {
        addAll(size, elements);
    }

    @Override
    public void addAll(int index, E[] elements) {
        insertAll(index, elements);
    }

    @Override
    public void addAll(Collection<? extends E> elements) {
        addAll(size, elements);
    }

    @Override
    public void addAll(int index, Collection<? extends E> elements) {
        insertAll(index, elements.toArray());
    }

    private void insertAll(int index, Object[] elements) {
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
    @SuppressWarnings("unchecked")
    public E get(int index) {
        return (E) elements[Objects.checkIndex(index, size)];
    }

    @Override
    public E remove(int index) {
        E removed = get(index);
        System.arraycopy(elements, index + 1, elements, index, size - index - 1);
        elements[--size] = null;
        return removed;
    }

    @Override
    public void set(int index, E element) {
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
