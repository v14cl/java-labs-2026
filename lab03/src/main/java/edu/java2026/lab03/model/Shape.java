package edu.java2026.lab03.model;

import java.io.Serializable;
import java.util.Objects;

public abstract class Shape implements Drawable, Serializable {
    private static final long serialVersionUID = 1L;
    private final String shapeColor;
    protected Shape(String shapeColor) { this.shapeColor = Objects.requireNonNull(shapeColor); }
    public String getShapeColor() { return shapeColor; }
    public abstract double calcArea();
    protected static double dimension(double value) {
        if (!Double.isFinite(value) || value <= 0) throw new IllegalArgumentException("Dimensions must be finite and positive");
        return value;
    }
    @Override public void draw() { System.out.println(this); }
    @Override public String toString() {
        return getClass().getSimpleName() + "{color='" + shapeColor + "', area=" + calcArea() + "}";
    }
}
