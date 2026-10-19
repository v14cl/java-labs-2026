package edu.java2026.lab06;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TranslatorTest {
    @Test void translatesWordsIgnoringEnglishCase() {
        Translator translator = Translator.sample();
        assertEquals("привіт, світ!", translator.translate("HELLO, World!"));
    }
    @Test void preservesUnknownWordsPunctuationAndWhitespace() {
        assertEquals("привіт\tunknown,\nсвіт  123", Translator.sample().translate("hello\tunknown,\nworld  123"));
        assertEquals("", Translator.sample().translate(""));
    }
    @Test void addsAndUpdatesPairsAndHandlesReplacementCharacters() {
        Translator translator = new Translator();
        translator.addWord("  Cat  ", "кіт");
        assertEquals("кіт", translator.translate("cat"));
        translator.addWord("CAT", "$кіт\\");
        assertEquals("$кіт\\", translator.translate("Cat"));
        assertEquals(1, translator.getDictionary().size());
        assertThrows(UnsupportedOperationException.class, () -> translator.getDictionary().clear());
    }
    @Test void supportsApostrophesAndRejectsInvalidPairs() {
        Translator translator = new Translator(); translator.addWord("don't", "не");
        assertEquals("не", translator.translate("DON'T"));
        assertThrows(IllegalArgumentException.class, () -> translator.addWord("two words", "два слова"));
        assertThrows(IllegalArgumentException.class, () -> translator.addWord("hello", "  "));
        assertThrows(IllegalArgumentException.class, () -> translator.addWord("", "текст"));
        assertThrows(NullPointerException.class, () -> translator.translate(null));
    }
}
