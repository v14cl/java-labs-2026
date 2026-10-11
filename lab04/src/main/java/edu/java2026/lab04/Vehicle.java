package edu.java2026.lab04;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class Vehicle<T extends Passenger> {
    private final int capacity;
    private final List<T> passengers = new ArrayList<>();
    protected Vehicle(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be positive");
        this.capacity = capacity;
    }
    public int getCapacity() { return capacity; }
    public int getOccupiedSeats() { return passengers.size(); }
    public List<T> getPassengers() { return List.copyOf(passengers); }
    public void board(T passenger) {
        Objects.requireNonNull(passenger);
        if (passengers.contains(passenger)) throw new IllegalArgumentException("Passenger is already on board");
        if (passengers.size() >= capacity) throw new IllegalStateException("No free seats");
        passengers.add(passenger);
    }
    public void disembark(T passenger) {
        if (!passengers.remove(passenger)) throw new IllegalArgumentException("Passenger is not on board");
    }
}
