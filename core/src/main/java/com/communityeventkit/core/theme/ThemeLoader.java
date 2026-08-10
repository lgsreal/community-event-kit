package com.communityeventkit.core.theme;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import jakarta.enterprise.context.ApplicationScoped;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads {@code themes/<name>.yml} from the working directory first, falling
 * back to the bundled themes on the classpath.
 */
@ApplicationScoped
public class ThemeLoader {

    private static final ObjectMapper MAPPER = new ObjectMapper(new YAMLFactory());

    private final Path themesDir;

    public ThemeLoader() {
        this(Path.of("themes"));
    }

    public ThemeLoader(Path themesDir) {
        this.themesDir = themesDir;
    }

    public Theme load(String name) {
        String themeName = name == null || name.isBlank() ? "minimal" : name;
        Path file = themesDir.resolve(themeName + ".yml");
        if (Files.isRegularFile(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                return MAPPER.readValue(in, Theme.class);
            } catch (IOException e) {
                throw new UncheckedIOException("Cannot read theme " + file, e);
            }
        }
        try (InputStream in = Thread.currentThread().getContextClassLoader()
                .getResourceAsStream("themes/" + themeName + ".yml")) {
            if (in == null) {
                return Theme.fallback();
            }
            return MAPPER.readValue(in, Theme.class);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read bundled theme " + themeName, e);
        }
    }
}
