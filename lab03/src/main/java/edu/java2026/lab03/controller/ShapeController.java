package edu.java2026.lab03.controller;

import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;
import edu.java2026.lab03.model.*;
import edu.java2026.lab03.view.ConsoleView;

public final class ShapeController {
    private final ShapeModel model;
    private final ConsoleView view;
    public ShapeController(ShapeModel model, ConsoleView view) { this.model = model; this.view = view; }
    public void run(Scanner input) {
        view.show(model.getShapes());
        while (true) {
            view.menu();
            if (!input.hasNextLine()) return;
            try { if (!execute(input.nextLine().trim(), input)) return; }
            catch (IllegalArgumentException ex) { view.message("Error: " + ex.getMessage()); }
            catch (NoSuchElementException ex) { return; }
        }
    }
    public boolean execute(String command, Scanner input) {
        switch (command) {
            case "0": return false;
            case "1": view.show(model.getShapes()); break;
            case "2": view.message("Total area: " + model.totalArea()); break;
            case "3":
                view.message("Type (circle, rectangle, triangle):");
                Class<? extends Shape> type = switch (input.nextLine().trim().toLowerCase(Locale.ROOT)) {
                    case "circle" -> Circle.class; case "rectangle" -> Rectangle.class; case "triangle" -> Triangle.class;
                    default -> throw new IllegalArgumentException("Unknown shape type");
                };
                view.message("Area: " + model.areaOf(type)); break;
            case "4": model.sortByArea(); view.show(model.getShapes()); break;
            case "5": model.sortByColor(); view.show(model.getShapes()); break;
            default: throw new IllegalArgumentException("Unknown command");
        }
        return true;
    }
}
