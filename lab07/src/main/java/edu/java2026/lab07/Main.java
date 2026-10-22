package edu.java2026.lab07;

import java.util.Scanner;

public final class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        System.out.println("List number 16, variant 6 (lambda). Enter n >= 2:");
        while (input.hasNextLine()) {
            try {
                int prime = LambdaPrimeSearch.find(Integer.parseInt(input.nextLine().strip()));
                System.out.printf("Prime: %d, binary: %s, ones: %d%n", prime, Integer.toBinaryString(prime), Integer.bitCount(prime));
                return;
            } catch (IllegalArgumentException ex) { System.out.println("Invalid n: " + ex.getMessage() + ". Try again:"); }
        }
    }
}
