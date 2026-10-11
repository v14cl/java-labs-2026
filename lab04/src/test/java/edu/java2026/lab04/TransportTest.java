package edu.java2026.lab04;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TransportTest {
    @Test void publicTransportAcceptsEveryPassengerType() {
        for (Vehicle<Passenger> vehicle : java.util.List.of(new Bus(3), new Taxi(3))) {
            vehicle.board(new Passenger("A")); vehicle.board(new Firefighter("B")); vehicle.board(new PoliceOfficer("C"));
            assertEquals(3, vehicle.getCapacity()); assertEquals(3, vehicle.getOccupiedSeats());
            assertThrows(IllegalStateException.class, () -> vehicle.board(new Passenger("D")));
        }
    }
    @Test void emergencyVehiclesAcceptTheirSpecialists() {
        FireEngine fireEngine = new FireEngine(1); Firefighter firefighter = new Firefighter("F");
        PoliceCar policeCar = new PoliceCar(1); PoliceOfficer officer = new PoliceOfficer("P");
        fireEngine.board(firefighter); policeCar.board(officer);
        assertEquals(1, fireEngine.getOccupiedSeats()); assertEquals(1, policeCar.getOccupiedSeats());
        fireEngine.disembark(firefighter); policeCar.disembark(officer);
        assertEquals(0, fireEngine.getOccupiedSeats()); assertEquals(0, policeCar.getOccupiedSeats());
    }
    @Test void rejectsMissingAndDuplicatePassengers() {
        Bus bus = new Bus(2); Passenger person = new Passenger("A");
        assertThrows(IllegalArgumentException.class, () -> bus.disembark(person));
        bus.board(person);
        assertThrows(IllegalArgumentException.class, () -> bus.board(person));
        assertThrows(NullPointerException.class, () -> bus.board(null));
        assertThrows(UnsupportedOperationException.class, () -> bus.getPassengers().clear());
    }
    @Test void roadTracksCurrentOccupancy() {
        Road road = new Road(); Bus bus = new Bus(2); FireEngine fireEngine = new FireEngine(2);
        Passenger person = new Passenger("A"); bus.board(person); fireEngine.board(new Firefighter("F"));
        road.addCarToRoad(bus); road.addCarToRoad(fireEngine);
        assertEquals(2, road.getCountOfHumans());
        bus.disembark(person); assertEquals(1, road.getCountOfHumans());
        assertThrows(IllegalArgumentException.class, () -> road.addCarToRoad(bus));
    }
    @Test void rejectsInvalidCapacity() { assertThrows(IllegalArgumentException.class, () -> new Taxi(0)); }
}
