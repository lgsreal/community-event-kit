package com.communityeventkit.generator.output;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** File writing shared by the generators. */
public final class Outputs {

    private Outputs() {
    }

    public static Path write(Path outputDir, String fileName, byte[] content) {
        try {
            Files.createDirectories(outputDir);
            Path file = outputDir.resolve(fileName);
            Files.write(file, content);
            return file;
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write " + fileName, e);
        }
    }

    public static Path write(Path outputDir, String fileName, String content) {
        return write(outputDir, fileName, content.getBytes(StandardCharsets.UTF_8));
    }
}
