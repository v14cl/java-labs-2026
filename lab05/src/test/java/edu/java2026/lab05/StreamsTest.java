package edu.java2026.lab05;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import edu.java2026.lab03.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class StreamsTest {
    @TempDir Path directory;
    @Test void findsFirstLineWithMaximumWords() throws IOException {
        Path file = directory.resolve("words.txt");
        Files.writeString(file, "one\n  два\tтри чотири  \na b c\n");
        assertEquals("  два\tтри чотири  ", WordLines.findMaximum(file).orElseThrow());
        Files.writeString(file, ""); assertTrue(WordLines.findMaximum(file).isEmpty());
        Files.writeString(file, "\n"); assertEquals("", WordLines.findMaximum(file).orElseThrow());
    }
    @Test void savesAndRestoresEveryShapeType() throws IOException {
        ShapeStorage storage = new ShapeStorage(); Path file = directory.resolve("shapes.ser");
        Shape[] original = ShapeModel.sample().getShapes(); storage.save(file, original);
        Shape[] restored = storage.load(file); assertEquals(original.length, restored.length);
        for (int i = 0; i < original.length; i++) {
            assertEquals(original[i].getClass(), restored[i].getClass());
            assertEquals(original[i].getShapeColor(), restored[i].getShapeColor());
            assertEquals(original[i].calcArea(), restored[i].calcArea());
            assertEquals(original[i].toString(), restored[i].toString());
        }
    }
    @Test void rejectsCorruptAndWrongObjectFiles() throws IOException {
        Path file = directory.resolve("bad.ser"); ShapeStorage storage = new ShapeStorage();
        Files.writeString(file, "broken"); assertThrows(IOException.class, () -> storage.load(file));
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(file))) { output.writeObject("wrong type"); }
        assertThrows(IOException.class, () -> storage.load(file));
        assertThrows(IOException.class, () -> storage.load(directory.resolve("missing")));
    }
    @Test void filtersShiftCharactersAndPreserveEof() throws IOException {
        StringWriter encrypted = new StringWriter();
        try (Writer writer = new EncryptingWriter(encrypted, 'A')) {
            writer.write('a'); writer.write(new char[]{'b', 'c'}, 0, 2); writer.write("de", 0, 2);
        }
        assertEquals((char) ('a' + 'A'), encrypted.toString().charAt(0));
        try (Reader reader = new DecryptingReader(new StringReader(encrypted.toString()), 'A')) {
            assertEquals('a', reader.read());
            StringWriter plain = new StringWriter(); reader.transferTo(plain);
            assertEquals("bcde", plain.toString()); assertEquals(-1, reader.read());
        }
    }
    @Test void fileCipherRoundTripsUnicodeAndOverflow() throws IOException {
        String text = "Hello\nПривіт\t😀\uFFFF\uD7FF";
        Path source = directory.resolve("source.txt"), encrypted = directory.resolve("cipher.enc"), restored = directory.resolve("restored.txt");
        Files.writeString(source, text);
        for (char key : new char[]{0, 'A', '\uFFFF'}) {
            CipherFiles.encrypt(source, encrypted, key); CipherFiles.decrypt(encrypted, restored, key);
            assertEquals(text, Files.readString(restored));
        }
        Files.writeString(source, ""); CipherFiles.encrypt(source, encrypted, 'A'); CipherFiles.decrypt(encrypted, restored, 'A');
        assertEquals("", Files.readString(restored));
    }
    @Test void cipherRejectsSameFileAndTruncatedCodeUnits() throws IOException {
        Path file = directory.resolve("source.txt"); Files.writeString(file, "unchanged");
        assertThrows(IllegalArgumentException.class, () -> CipherFiles.encrypt(file, file, 'a'));
        assertEquals("unchanged", Files.readString(file));
        Files.write(file, new byte[]{1});
        assertThrows(EOFException.class, () -> CipherFiles.decrypt(file, directory.resolve("out"), 'a'));
    }
    @Test void countsTagsAndSortsByNameAndFrequency() {
        Map<String, Integer> counts = TagCounter.fromHtml("<!doctype html><html><head><title>T</title></head><body><!-- <fake> --><DIV><p>A</p><p>B</p><br></DIV><script>let x = '<fake>';</script></body></html>");
        assertEquals(2, counts.get("p")); assertEquals(1, counts.get("div"));
        assertFalse(counts.containsKey("fake")); assertFalse(counts.containsKey("#root"));
        assertEquals(List.of("body", "br", "div", "head", "html", "p", "script", "title"), new ArrayList<>(counts.keySet()));
        List<Map.Entry<String, Integer>> sorted = TagCounter.byFrequency(counts);
        assertEquals("p", sorted.get(sorted.size() - 1).getKey());
        assertEquals("body", sorted.get(0).getKey());
        assertThrows(IllegalArgumentException.class, () -> TagCounter.fromUrl("file:///tmp/a"));
    }
}
