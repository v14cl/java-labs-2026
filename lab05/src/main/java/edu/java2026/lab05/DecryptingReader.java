package edu.java2026.lab05;

import java.io.FilterReader;
import java.io.IOException;
import java.io.Reader;
import java.util.Objects;

public final class DecryptingReader extends FilterReader {
    private final char key;
    public DecryptingReader(Reader input, char key) { super(input); this.key = key; }
    @Override public int read() throws IOException {
        int character = in.read();
        return character < 0 ? -1 : (char) (character - key);
    }
    @Override public int read(char[] text, int offset, int length) throws IOException {
        Objects.checkFromIndexSize(offset, length, text.length);
        int count = in.read(text, offset, length);
        for (int i = offset; i < offset + count; i++) text[i] = (char) (text[i] - key);
        return count;
    }
}
