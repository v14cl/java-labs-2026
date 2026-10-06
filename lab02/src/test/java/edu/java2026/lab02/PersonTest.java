package edu.java2026.lab02;

import com.google.gson.Gson;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PersonTest {
    @Test void satisfiesEqualsAndHashCodeContract() { EqualsVerifier.forClass(Person.class).verify(); }
    @Test void jsonRoundTripPreservesAllFields() {
        Person original = new Person("Шевченко", "Тарас \"Т\"", 25);
        Gson gson = new Gson();
        Person copy = gson.fromJson(gson.toJson(original), Person.class);
        assertNotSame(original, copy); assertEquals(original, copy); assertEquals(original.hashCode(), copy.hashCode());
    }
    @Test void comparesAllFields() {
        Person person = new Person("A", "B", 20);
        assertNotEquals(person, new Person("C", "B", 20));
        assertNotEquals(person, new Person("A", "C", 20));
        assertNotEquals(person, new Person("A", "B", 21));
        assertNotEquals(person, null); assertNotEquals(person, "A B");
    }
    @Test void rejectsInvalidConstruction() {
        assertThrows(IllegalArgumentException.class, () -> new Person("A", "B", -1));
        assertThrows(NullPointerException.class, () -> new Person(null, "B", 1));
    }
}
