package edu.java2026.lab06;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Translator {
    private static final Pattern ENGLISH_WORD = Pattern.compile("[A-Za-z]+(?:['’][A-Za-z]+)*");
    private final HashMap<String, String> dictionary = new HashMap<>();

    public void addWord(String english, String ukrainian) {
        String key = Objects.requireNonNull(english).strip().toLowerCase(Locale.ROOT);
        String value = Objects.requireNonNull(ukrainian).strip();
        if (!ENGLISH_WORD.matcher(key).matches() || value.isEmpty())
            throw new IllegalArgumentException("Enter one English word and a nonempty translation");
        dictionary.put(key, value);
    }

    /** Unknown words, punctuation, and whitespace are preserved verbatim. */
    public String translate(String phrase) {
        Matcher matcher = ENGLISH_WORD.matcher(Objects.requireNonNull(phrase));
        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            String word = matcher.group();
            String translation = dictionary.getOrDefault(word.toLowerCase(Locale.ROOT), word);
            matcher.appendReplacement(result, Matcher.quoteReplacement(translation));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    public Map<String, String> getDictionary() { return Map.copyOf(dictionary); }

    public static Translator sample() {
        Translator translator = new Translator();
        translator.addWord("hello", "привіт"); translator.addWord("world", "світ");
        translator.addWord("java", "джава"); translator.addWord("is", "є");
        translator.addWord("language", "мова"); translator.addWord("good", "добрий");
        translator.addWord("morning", "ранок");
        return translator;
    }
}
