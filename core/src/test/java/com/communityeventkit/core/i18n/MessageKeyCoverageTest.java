package com.communityeventkit.core.i18n;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Every key the code and the templates ask for must exist, otherwise the pages
 * render {@code !some.key!} to the user.
 */
class MessageKeyCoverageTest {

    private static final Pattern USAGE = Pattern.compile(
            "(?:get|format)\\(\\s*['\"]([a-zA-Z0-9._]+)['\"]");

    @Test
    void everyRequestedKeyIsTranslated() throws IOException {
        Properties defaults = load("msg.properties");
        Properties english = load("msg_en.properties");
        Properties portuguese = load("msg_pt_BR.properties");

        Set<String> missing = new LinkedHashSet<>();
        for (String key : requestedKeys()) {
            if (!defaults.containsKey(key) || !english.containsKey(key) || !portuguese.containsKey(key)) {
                missing.add(key);
            }
        }
        assertTrue(missing.isEmpty(), "Message keys without a translation: " + missing);
    }

    /** Scans the whole repository: every module resolves through the same bundles. */
    private static Set<String> requestedKeys() throws IOException {
        Set<String> keys = new LinkedHashSet<>();
        Path repository = Path.of("..").toRealPath();
        List<String> extensions = List.of(".java", ".html", ".txt");
        try (Stream<Path> files = Files.walk(repository)) {
            files.filter(Files::isRegularFile)
                    .filter(file -> !file.toString().contains("/target/"))
                    .filter(file -> extensions.stream().anyMatch(file.getFileName().toString()::endsWith))
                    .forEach(file -> collect(file, keys));
        }
        return keys;
    }

    private static void collect(Path file, Set<String> keys) {
        try {
            Matcher matcher = USAGE.matcher(Files.readString(file));
            while (matcher.find()) {
                String key = matcher.group(1);
                if (key.contains(".") && !key.startsWith("cek.") && !key.startsWith("quarkus.")) {
                    keys.add(key);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + file, e);
        }
    }

    private static Properties load(String name) throws IOException {
        Properties properties = new Properties();
        try (var in = MessageKeyCoverageTest.class.getResourceAsStream("/messages/" + name)) {
            properties.load(in);
        }
        return properties;
    }
}
