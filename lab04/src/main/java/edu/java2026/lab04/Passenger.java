package edu.java2026.lab04;

import java.util.Objects;

public class Passenger {
    private final String name;
    public Passenger(String name) { this.name = Objects.requireNonNull(name); }
    public String getName() { return name; }
    @Override public String toString() { return getClass().getSimpleName() + "{" + name + "}"; }
}
