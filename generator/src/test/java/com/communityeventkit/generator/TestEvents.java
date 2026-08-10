package com.communityeventkit.generator;

import java.nio.file.Path;

/** The sample event shipped with the repository, used across the tests. */
final class TestEvents {

    static final Path SAMPLE = Path.of("..", "events", "aug26.yml");

    private TestEvents() {
    }
}
