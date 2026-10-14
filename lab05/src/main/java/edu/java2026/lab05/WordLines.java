package edu.java2026.lab05;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public final class WordLines {
    private WordLines() {}
    /** Returns the first maximum, including an empty line; empty files return Optional.empty(). */
    public static Optional<String> findMaximum(Path path) throws IOException {
        String result = null;
        int maximum = -1;
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            for (String line; (line = reader.readLine()) != null;) {
                String trimmed = line.strip();
                int count = trimmed.isEmpty() ? 0 : trimmed.split("(?U)\\s+").length;
                if (count > maximum) { maximum = count; result = line; }
            }
        }
        return Optional.ofNullable(result);
    }
}
