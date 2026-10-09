package edu.java2026.lab03.model;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;

public final class ShapeModel {
    private Shape[] shapes;
    public ShapeModel(Shape[] shapes) { setShapes(shapes); }
    public Shape[] getShapes() { return shapes.clone(); }
    public void setShapes(Shape[] shapes) {
        if (shapes == null || Arrays.stream(shapes).anyMatch(Objects::isNull))
            throw new IllegalArgumentException("Shape array cannot contain null");
        this.shapes = shapes.clone();
    }
    public double totalArea() { return Arrays.stream(shapes).mapToDouble(Shape::calcArea).sum(); }
    public double areaOf(Class<? extends Shape> type) {
        return Arrays.stream(shapes).filter(type::isInstance).mapToDouble(Shape::calcArea).sum();
    }
    public void sortByArea() { Arrays.sort(shapes, Comparator.comparingDouble(Shape::calcArea)); }
    public void sortByColor() { Arrays.sort(shapes, Comparator.comparing(Shape::getShapeColor)); }
    public static ShapeModel sample() {
        return new ShapeModel(new Shape[]{
            new Circle("red", 1), new Rectangle("blue", 2, 3), new Triangle("green", 3, 4, 5),
            new Circle("yellow", 2), new Rectangle("red", 4, 5), new Triangle("blue", 5, 5, 6),
            new Circle("green", 3), new Rectangle("yellow", 6, 7), new Triangle("red", 6, 8, 10),
            new Circle("blue", 4), new Rectangle("green", 8, 9), new Triangle("yellow", 13, 14, 15)});
    }
}
