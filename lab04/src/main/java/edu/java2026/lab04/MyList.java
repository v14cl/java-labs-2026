package edu.java2026.lab04;

import java.util.Collection;

public interface MyList<E> {
    void add(E element);
    void add(int index, E element);
    void addAll(E[] elements);
    void addAll(int index, E[] elements);
    void addAll(Collection<? extends E> elements);
    void addAll(int index, Collection<? extends E> elements);
    E get(int index);
    E remove(int index);
    void set(int index, E element);
    int indexOf(Object element);
    int size();
    Object[] toArray();
}
