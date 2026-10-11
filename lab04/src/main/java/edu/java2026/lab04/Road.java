package edu.java2026.lab04;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Road {
    private final List<Vehicle<? extends Passenger>> carsInRoad = new ArrayList<>();
    public void addCarToRoad(Vehicle<? extends Passenger> vehicle) {
        Objects.requireNonNull(vehicle);
        if (carsInRoad.contains(vehicle)) throw new IllegalArgumentException("Vehicle is already on this road");
        carsInRoad.add(vehicle);
    }
    public List<Vehicle<? extends Passenger>> getCarsInRoad() { return List.copyOf(carsInRoad); }
    public int getCountOfHumans() {
        int count = 0;
        for (Vehicle<? extends Passenger> vehicle : carsInRoad) count += vehicle.getOccupiedSeats();
        return count;
    }
}
