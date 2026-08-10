package com.communityeventkit.generator;

import java.nio.file.Path;
import java.util.Set;

/**
 * What to generate. The CLI and the admin UI both build one of these and share
 * everything downstream.
 */
public record GenerationRequest(
        Path eventFile,
        Set<String> outputs,
        String theme,
        String locale,
        String provider,
        Path outputDir) {

    public GenerationRequest {
        outputs = outputs == null ? Set.of() : Set.copyOf(outputs);
    }

    public boolean includesEverythingDefault() {
        return outputs.isEmpty();
    }
}
