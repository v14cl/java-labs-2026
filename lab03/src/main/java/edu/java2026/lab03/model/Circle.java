package edu.java2026.lab03.model;

public final class Circle extends Shape {
    private static final long serialVersionUID = 1L;
    private final double radius;
    public Circle(String color, double radius) { super(color); this.radius = dimension(radius); }
    @Override public double calcArea() { return Math.PI * radius * radius; }
    @Override public String toString() { return super.toString() + " radius=" + radius; }
}
