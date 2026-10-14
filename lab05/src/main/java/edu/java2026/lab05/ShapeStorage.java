package edu.java2026.lab05;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Objects;
import edu.java2026.lab03.model.Shape;

public final class ShapeStorage {
    public void save(Path file, Shape[] shapes) throws IOException {
        if (shapes == null || Arrays.stream(shapes).anyMatch(Objects::isNull))
            throw new IllegalArgumentException("Invalid shape array");
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(file))) {
            output.writeObject(shapes);
        }
    }
    public Shape[] load(Path file) throws IOException {
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(file))) {
            input.setObjectInputFilter(ObjectInputFilter.Config.createFilter(
                    "maxdepth=10;maxrefs=100000;maxarray=10000;edu.java2026.lab03.model.*;java.lang.String;!*"));
            Object value = input.readObject();
            if (!(value instanceof Shape[] shapes) || Arrays.stream(shapes).anyMatch(Objects::isNull))
                throw new IOException("Expected an array of shapes");
            return shapes;
        } catch (ClassNotFoundException ex) { throw new IOException("Unknown object class", ex); }
    }
}
