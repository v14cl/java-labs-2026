package edu.java2026.lab04;

public final class Main {
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--hard")) {
            HardTasks.run();
            return;
        }
        Bus bus = new Bus(30);
        Taxi taxi = new Taxi(4);
        FireEngine fireEngine = new FireEngine(6);
        PoliceCar policeCar = new PoliceCar(4);
        bus.board(new Passenger("Anna")); bus.board(new Firefighter("Ivan"));
        taxi.board(new PoliceOfficer("Oleh")); fireEngine.board(new Firefighter("Petro"));
        policeCar.board(new PoliceOfficer("Iryna"));
        Road road = new Road();
        road.addCarToRoad(bus); road.addCarToRoad(taxi); road.addCarToRoad(fireEngine); road.addCarToRoad(policeCar);
        System.out.println("Passengers on road: " + road.getCountOfHumans());
    }
}
