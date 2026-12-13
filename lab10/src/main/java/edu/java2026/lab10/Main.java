package edu.java2026.lab10;

import edu.java2026.lab05.CipherFiles;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.lang.reflect.InaccessibleObjectException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.ResourceBundle;
import java.util.Scanner;

public final class Main {
    private static final Logger LOG = LogManager.getLogger(Main.class);
    private static final Locale UKRAINIAN = Locale.forLanguageTag("uk");

    private ResourceBundle messages = bundle(UKRAINIAN);

    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in, StandardCharsets.UTF_8)) {
            new Main().run(input);
        }
    }

    private void run(Scanner input) {
        while (true) {
            System.out.println(messages.getString("menu"));
            if (!input.hasNextLine()) {
                return;
            }
            try {
                switch (input.nextLine().strip()) {
                    case "1" -> reflect(input);
                    case "2" -> processFile(input, true);
                    case "3" -> processFile(input, false);
                    case "4" -> chooseLanguage(input);
                    case "0" -> { return; }
                    default -> System.out.println(messages.getString("invalidChoice"));
                }
            } catch (NoSuchElementException e) {
                return;
            }
        }
    }

    private void reflect(Scanner input) {
        String keyboard = new String(read(input, "reflection.input"));
        String literal = "Lab 10 string literal";
        String originalLiteral = new String(literal.toCharArray());
        String replacement = messages.getString("reflection.replacement");
        try {
            try {
                showChange("reflection.literal", literal, replacement);
            } finally {
                if (!literal.equals(originalLiteral)) {
                    StringReflection.replaceValue(literal, originalLiteral);
                }
            }
            showChange("reflection.keyboard", keyboard, replacement);
        } catch (InaccessibleObjectException e) {
            LOG.error("Start Java with --add-opens=java.base/java.lang=ALL-UNNAMED");
        } catch (ReflectiveOperationException e) {
            LOG.error("Could not change the string using reflection.", e);
        }
    }

    private void showChange(String label, String text, String replacement) throws ReflectiveOperationException {
        System.out.println(messages.getString(label));
        System.out.printf(messages.getString("reflection.before"), text);
        StringReflection.replaceValue(text, replacement);
        System.out.printf(messages.getString("reflection.after"), text);
    }

    private void processFile(Scanner input, boolean encrypt) {
        String operation = encrypt ? "Encrypt" : "Decrypt";
        LOG.info("{} requested", operation);
        try {
            Path source = readPath(input, "file.source");
            Path destination = readPath(input, "file.destination");
            String key = read(input, "file.key");
            if (key.length() != 1) {
                LOG.warn(messages.getString("file.invalidKey"));
                return;
            }

            LOG.debug("{}: {} -> {}", operation, source, destination);
            LOG.trace("Starting file stream");
            if (encrypt) {
                CipherFiles.encrypt(source, destination, key.charAt(0));
            } else {
                CipherFiles.decrypt(source, destination, key.charAt(0));
            }
            LOG.info("{} completed", operation);
            System.out.println(messages.getString("file.done"));
        } catch (IOException | IllegalArgumentException e) {
            LOG.error("Could not process the file.");
            LOG.debug("File operation failed", e);
        }
    }

    private Path readPath(Scanner input, String key) {
        String path = read(input, key).strip();
        if (path.isEmpty()) {
            throw new IllegalArgumentException("The path cannot be empty.");
        }
        return Path.of(path);
    }

    private void chooseLanguage(Scanner input) {
        switch (read(input, "language").strip()) {
            case "1" -> messages = bundle(UKRAINIAN);
            case "2" -> messages = bundle(Locale.ENGLISH);
            default -> System.out.println(messages.getString("invalidChoice"));
        }
    }

    private String read(Scanner input, String key) {
        System.out.println(messages.getString(key));
        return input.nextLine();
    }

    private static ResourceBundle bundle(Locale locale) {
        return ResourceBundle.getBundle("location.messages", locale,
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
    }
}
