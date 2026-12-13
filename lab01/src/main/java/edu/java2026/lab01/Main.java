package edu.java2026.lab01;

import java.util.Arrays;
import java.util.Scanner;

public final class Main {
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--hard")) {
            HotReloadDemo.main(Arrays.copyOfRange(args, 1, args.length));
            return;
        }
        Scanner scanner = new Scanner(System.in);
        System.out.println("List number 16, variant 6. Find a prime <= n with the most binary ones.");
        while (scanner.hasNextLine()) {
            try {
                int n = Integer.parseInt(scanner.nextLine().trim());
                int prime = PrimeSearch.find(n);
                System.out.printf("Prime: %d, binary: %s, ones: %d%n",
                        prime, Integer.toBinaryString(prime), PrimeSearch.countBinaryOnes(prime));
                return;
            } catch (IllegalArgumentException exception) {
                System.out.println("Invalid n: " + exception.getMessage() + ". Enter n >= 2:");
            }
        }
    }
}
