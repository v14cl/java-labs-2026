package edu.java2026.lab02;

import java.util.Objects;

public final class Person {
    private final String surname;
    private final String name;
    private final int age;

    public Person(String surname, String name, int age) {
        this.surname = Objects.requireNonNull(surname);
        this.name = Objects.requireNonNull(name);
        if (age < 0) throw new IllegalArgumentException("Age cannot be negative");
        this.age = age;
    }
    public String getSurname() { return surname; }
    public String getName() { return name; }
    public int getAge() { return age; }

    @Override public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Person person)) return false;
        return age == person.age && Objects.equals(surname, person.surname) && Objects.equals(name, person.name);
    }
    @Override public int hashCode() { return Objects.hash(surname, name, age); }
    @Override public String toString() { return "Person{surname='" + surname + "', name='" + name + "', age=" + age + "}"; }
}
