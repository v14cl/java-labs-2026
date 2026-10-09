package edu.java2026.lab03;

import java.util.Scanner;
import edu.java2026.lab03.controller.ShapeController;
import edu.java2026.lab03.model.ShapeModel;
import edu.java2026.lab03.view.ConsoleView;

public final class Main {
    public static void main(String[] args) {
        new ShapeController(ShapeModel.sample(), new ConsoleView()).run(new Scanner(System.in));
    }
}
