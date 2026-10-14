package edu.java2026.lab05;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public final class CipherFiles {
    private CipherFiles() {}
    public static void encrypt(Path source, Path destination, char key) throws IOException {
        checkPaths(source, destination);
        try (Reader reader = Files.newBufferedReader(source, StandardCharsets.UTF_8);
             Writer writer = new EncryptingWriter(new BinaryWriter(Files.newOutputStream(destination)), key)) {
            reader.transferTo(writer);
        }
    }
    public static void decrypt(Path source, Path destination, char key) throws IOException {
        checkPaths(source, destination);
        try (Reader reader = new DecryptingReader(new BinaryReader(Files.newInputStream(source)), key);
             Writer writer = Files.newBufferedWriter(destination, StandardCharsets.UTF_8)) {
            reader.transferTo(writer);
        }
    }
    private static void checkPaths(Path source, Path destination) throws IOException {
        if (source.toAbsolutePath().normalize().equals(destination.toAbsolutePath().normalize())
                || (Files.exists(destination) && Files.isSameFile(source, destination)))
            throw new IllegalArgumentException("Choose different source and destination files");
    }
    // Shifted UTF-16 values may be isolated surrogates, so store raw two-byte code units.
    private static final class BinaryWriter extends Writer {
        private final DataOutputStream stream;
        BinaryWriter(OutputStream stream) { this.stream = new DataOutputStream(new BufferedOutputStream(stream)); }
        @Override public void write(char[] text, int offset, int length) throws IOException {
            Objects.checkFromIndexSize(offset, length, text.length);
            for (int i = offset; i < offset + length; i++) stream.writeChar(text[i]);
        }
        @Override public void flush() throws IOException { stream.flush(); }
        @Override public void close() throws IOException { stream.close(); }
    }
    private static final class BinaryReader extends Reader {
        private final InputStream stream;
        BinaryReader(InputStream stream) { this.stream = new BufferedInputStream(stream); }
        @Override public int read(char[] text, int offset, int length) throws IOException {
            Objects.checkFromIndexSize(offset, length, text.length);
            if (length == 0) return 0;
            int count = 0;
            while (count < length) {
                int high = stream.read();
                if (high < 0) return count == 0 ? -1 : count;
                int low = stream.read();
                if (low < 0) throw new EOFException("Incomplete cipher character");
                text[offset + count++] = (char) ((high << 8) | low);
            }
            return count;
        }
        @Override public void close() throws IOException { stream.close(); }
    }
}
