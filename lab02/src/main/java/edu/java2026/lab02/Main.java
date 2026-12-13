package edu.java2026.lab02;

import com.google.gson.Gson;

public final class Main {
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--hard")) {
            HardTasks.run();
            return;
        }
        Person original = new Person("Shevchenko", "Taras", 25);
        Gson gson = new Gson();
        String json = gson.toJson(original);
        Person restored = gson.fromJson(json, Person.class);
        System.out.println("Original: " + original);
        System.out.println("JSON: " + json);
        System.out.println("Restored: " + restored);
        System.out.println("Equal: " + original.equals(restored));
    }
}
