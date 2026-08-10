package com.communityeventkit.generator.output;

import com.communityeventkit.core.ai.AiProvider;
import com.communityeventkit.core.model.Event;
import com.communityeventkit.core.theme.Theme;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Produces one asset from an event. Implementations are CDI beans and are
 * discovered through {@code @All List<OutputGenerator>}, so adding an output
 * type means adding a bean and nothing else.
 */
public interface OutputGenerator {

    String id();

    /** File written into the output directory. */
    String fileName();

    /** Whether a plain {@code generate} run (no subset flags) includes this. */
    default boolean enabledByDefault() {
        return true;
    }

    void generate(Event event, Theme theme, AiProvider ai, Locale locale, Path outputDir);
}
