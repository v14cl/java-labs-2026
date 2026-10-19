package edu.java2026.lab06;

import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.TreeMap;

public final class Main {
    public static void main(String[] args) {
        Translator translator = Translator.sample();
        Scanner input = new Scanner(System.in);
        while (true) {
            System.out.println("1 Translate | 2 Add/update word | 3 Show dictionary | 0 Exit");
            if (!input.hasNextLine()) return;
            try {
                switch (input.nextLine().strip()) {
                    case "0": return;
                    case "1":
                        System.out.println("English phrase:");
                        System.out.println(translator.translate(input.nextLine())); break;
                    case "2":
                        System.out.println("English word:"); String word = input.nextLine();
                        System.out.println("Ukrainian translation:"); translator.addWord(word, input.nextLine());
                        System.out.println("Saved"); break;
                    case "3": new TreeMap<>(translator.getDictionary()).forEach((en, uk) -> System.out.println(en + " = " + uk)); break;
                    default: System.out.println("Unknown command");
                }
            } catch (IllegalArgumentException ex) { System.out.println("Error: " + ex.getMessage()); }
            catch (NoSuchElementException ex) { return; }
        }
    }
}
