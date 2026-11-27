package edu.java2026.lab05;

import java.io.FilterWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.Objects;

public final class EncryptingWriter extends FilterWriter {
    private final char key;
    public EncryptingWriter(Writer output, char key) { super(output); this.key = key; }
    @Override public void write(int character) throws IOException { out.write((char) (character + key)); }
    @Override public void write(char[] text, int offset, int length) throws IOException {
        Objects.checkFromIndexSize(offset, length, text.length);
        for (int i = offset; i < offset + length; i++) write(text[i]);
    }
    @Override public void write(String text, int offset, int length) throws IOException {
        Objects.checkFromIndexSize(offset, length, text.length());
        for (int i = offset; i < offset + length; i++) write(text.charAt(i));
    }
}
