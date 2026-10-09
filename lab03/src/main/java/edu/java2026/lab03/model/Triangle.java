package edu.java2026.lab03.model;

public final class Triangle extends Shape {
    private static final long serialVersionUID = 1L;
    private final double a, b, c;
    public Triangle(String color, double a, double b, double c) {
        super(color); this.a = dimension(a); this.b = dimension(b); this.c = dimension(c);
        if (a + b <= c || b + c <= a || a + c <= b) throw new IllegalArgumentException("Triangle inequality is violated");
    }
    @Override public double calcArea() {
        double s = (a + b + c) / 2;
        return Math.sqrt(s * (s - a) * (s - b) * (s - c));
    }
    @Override public String toString() { return super.toString() + " sides=" + a + "," + b + "," + c; }
}
