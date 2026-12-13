package edu.java2026.lab02;

public interface MyList {
    void add(Object element);
    void add(int index, Object element);
    void addAll(Object[] elements);
    void addAll(int index, Object[] elements);
    Object get(int index);
    Object remove(int index);
    void set(int index, Object element);
    int indexOf(Object element);
    int size();
    Object[] toArray();
}
