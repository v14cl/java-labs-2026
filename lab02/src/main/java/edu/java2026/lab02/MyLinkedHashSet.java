package edu.java2026.lab02;

import java.util.AbstractSet;
import java.util.Iterator;
import java.util.LinkedHashMap;

public final class MyLinkedHashSet extends AbstractSet<Object> {
    private final LinkedHashMap<Object, Boolean> elements = new LinkedHashMap<>();

    @Override
    public boolean add(Object element) {
        return elements.put(element, Boolean.TRUE) == null;
    }

    @Override
    public boolean contains(Object element) {
        return elements.containsKey(element);
    }

    @Override
    public boolean remove(Object element) {
        return elements.remove(element) != null;
    }

    @Override
    public Iterator<Object> iterator() {
        return elements.keySet().iterator();
    }

    @Override
    public int size() {
        return elements.size();
    }

    @Override
    public void clear() {
        elements.clear();
    }
}
