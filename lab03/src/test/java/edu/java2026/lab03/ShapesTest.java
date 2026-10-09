package edu.java2026.lab03;

import edu.java2026.lab03.model.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ShapesTest {
    @Test void computesAreas() {
        assertEquals(6, new Rectangle("red", 2, 3).calcArea(), 1e-9);
        assertEquals(6, new Triangle("blue", 3, 4, 5).calcArea(), 1e-9);
        assertEquals(4 * Math.PI, new Circle("green", 2).calcArea(), 1e-9);
    }
    @Test void rejectsInvalidGeometry() {
        assertThrows(IllegalArgumentException.class, () -> new Circle("red", -1));
        assertThrows(IllegalArgumentException.class, () -> new Rectangle("red", 0, 2));
        assertThrows(IllegalArgumentException.class, () -> new Triangle("red", 1, 2, 3));
        assertThrows(IllegalArgumentException.class, () -> new Circle("red", Double.NaN));
    }
    @Test void sumsAllAndSelectedTypes() {
        ShapeModel model = new ShapeModel(new Shape[]{new Circle("red", 1), new Rectangle("blue", 2, 3), new Triangle("red", 3, 4, 5)});
        assertEquals(12 + Math.PI, model.totalArea(), 1e-9);
        assertEquals(6, model.areaOf(Triangle.class), 1e-9);
        assertEquals(0, new ShapeModel(new Shape[0]).totalArea());
    }
    @Test void sortsWithComparators() {
        ShapeModel model = ShapeModel.sample();
        assertTrue(model.getShapes().length >= 10);
        model.sortByArea();
        Shape[] shapes = model.getShapes();
        for (int i = 1; i < shapes.length; i++) assertTrue(shapes[i - 1].calcArea() <= shapes[i].calcArea());
        model.sortByColor(); shapes = model.getShapes();
        for (int i = 1; i < shapes.length; i++) assertTrue(shapes[i - 1].getShapeColor().compareTo(shapes[i].getShapeColor()) <= 0);
    }
    @Test void protectsArrayOwnership() {
        Shape[] source = {new Circle("red", 1)};
        ShapeModel model = new ShapeModel(source);
        source[0] = null; model.getShapes()[0] = null;
        assertNotNull(model.getShapes()[0]);
        assertThrows(IllegalArgumentException.class, () -> model.setShapes(new Shape[]{null}));
    }
}
