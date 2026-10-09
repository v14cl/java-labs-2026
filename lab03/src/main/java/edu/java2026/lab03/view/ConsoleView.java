package edu.java2026.lab03.view;

import edu.java2026.lab03.model.Shape;

public final class ConsoleView {
    public void message(String text) { System.out.println(text); }
    public void show(Shape[] shapes) {
        if (shapes.length == 0) message("No shapes found");
        for (Shape shape : shapes) shape.draw();
    }
    public void menu() { message("1 Show | 2 Total area | 3 Area by type | 4 Sort by area | 5 Sort by color | 0 Exit"); }
}
