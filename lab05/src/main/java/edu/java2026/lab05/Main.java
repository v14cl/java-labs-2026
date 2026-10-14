package edu.java2026.lab05;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import edu.java2026.lab03.controller.ShapeController;
import edu.java2026.lab03.model.ShapeModel;
import edu.java2026.lab03.view.ConsoleView;

public final class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        ShapeModel model = ShapeModel.sample();
        ConsoleView view = new ConsoleView();
        ShapeController controller = new ShapeController(model, view);
        ShapeStorage storage = new ShapeStorage();
        view.show(model.getShapes());
        while (true) {
            view.menu();
            view.message("6 Save | 7 Load | 8 Line with most words | 9 Encrypt | 10 Decrypt | 11 URL tag counts");
            if (!input.hasNextLine()) return;
            String command = input.nextLine().trim();
            try {
                switch (command) {
                    case "6" -> { storage.save(readPath(input, "Output file:"), model.getShapes()); view.message("Saved"); }
                    case "7" -> { model.setShapes(storage.load(readPath(input, "Input file:"))); view.show(model.getShapes()); }
                    case "8" -> view.message(WordLines.findMaximum(readPath(input, "UTF-8 input file:")).orElse("Empty file"));
                    case "9", "10" -> {
                        Path source = readPath(input, "Source file:");
                        Path destination = readPath(input, "Destination file:");
                        view.message("Key character:");
                        String key = input.nextLine();
                        if (key.length() != 1) throw new IllegalArgumentException("Enter one UTF-16 character as the key");
                        if (command.equals("9")) CipherFiles.encrypt(source, destination, key.charAt(0));
                        else CipherFiles.decrypt(source, destination, key.charAt(0));
                        view.message("Done");
                    }
                    case "11" -> {
                        view.message("URL (e.g. https://example.com):");
                        Map<String, Integer> counts = TagCounter.fromUrl(input.nextLine().trim());
                        view.message("Alphabetical:");
                        new TreeMap<>(counts).forEach((tag, count) -> view.message(tag + ": " + count));
                        view.message("By frequency:");
                        TagCounter.byFrequency(counts).forEach(e -> view.message(e.getKey() + ": " + e.getValue()));
                    }
                    default -> { if (!controller.execute(command, input)) return; }
                }
            } catch (IOException | IllegalArgumentException ex) { view.message("Error: " + ex.getMessage()); }
            catch (NoSuchElementException ex) { return; }
        }
    }
    private static Path readPath(Scanner input, String prompt) {
        System.out.println(prompt);
        String value = input.nextLine().trim();
        if (value.isEmpty()) throw new IllegalArgumentException("Path must not be empty");
        return Path.of(value);
    }
}
