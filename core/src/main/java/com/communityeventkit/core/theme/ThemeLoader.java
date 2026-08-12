package com.communityeventkit.core.theme;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import jakarta.enterprise.context.ApplicationScoped;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * Loads {@code themes/<name>.yml} from the working directory first, falling
 * back to the bundled themes on the classpath.
 */
@ApplicationScoped
public class ThemeLoader {

    private static final List<String> BUNDLED = List.of("dark", "minimal");

    private static final ObjectMapper MAPPER = new ObjectMapper(new YAMLFactory());

    private final Path themesDir;

    public ThemeLoader() {
        this(Path.of("themes"));
    }

    public ThemeLoader(Path themesDir) {
        this.themesDir = themesDir;
    }

    /** Theme files next to the working directory, or the two bundled ones. */
    public List<String> names() {
        if (Files.isDirectory(themesDir)) {
            try (Stream<Path> files = Files.list(themesDir)) {
                List<String> names = files
                        .map(file -> file.getFileName().toString())
                        .filter(name -> name.endsWith(".yml"))
                        .map(name -> name.substring(0, name.length() - ".yml".length()))
                        .filter(ThemeLoader::isSafeThemeName)
                        .sorted()
                        .toList();
                if (!names.isEmpty()) {
                    return names;
                }
            } catch (IOException e) {
                throw new UncheckedIOException("Cannot list themes in " + themesDir, e);
            }
        }
        return BUNDLED;
    }

    public Theme load(String name) {
        String themeName = name == null || name.isBlank() ? "minimal" : name;
        if (!isSafeThemeName(themeName)) {
            return Theme.fallback();
        }
        Path base = themesDir.toAbsolutePath().normalize();
        Path file = base.resolve(themeName + ".yml").normalize();
        if (file.startsWith(base) && Files.isRegularFile(file)) {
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

    /** Rejects names that could escape the themes directory or target hidden files. */
    private static boolean isSafeThemeName(String themeName) {
        if (themeName.isBlank() || themeName.length() > 64) {
            return false;
        }
        if (themeName.startsWith(".") || themeName.indexOf('/') >= 0 || themeName.indexOf('\\') >= 0) {
            return false;
        }
        return true;
    }
}
