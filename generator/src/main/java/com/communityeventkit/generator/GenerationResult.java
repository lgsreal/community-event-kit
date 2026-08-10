package com.communityeventkit.generator;

import java.nio.file.Path;
import java.util.List;

/** Files produced by one generation run. */
public record GenerationResult(Path outputDir, List<String> files) {

    public GenerationResult {
        files = files == null ? List.of() : List.copyOf(files);
    }
}
