package edu.java2026.lab03.model;

public final class Rectangle extends Shape {
    private static final long serialVersionUID = 1L;
    private final double width;
    private final double height;
    public Rectangle(String color, double width, double height) {
        super(color); this.width = dimension(width); this.height = dimension(height);
    }
    @Override public double calcArea() { return width * height; }
    @Override public String toString() { return super.toString() + " width=" + width + " height=" + height; }
}
