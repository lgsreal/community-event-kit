package com.communityeventkit.generator.output.text;

import com.communityeventkit.core.ai.AiProvider;
import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.model.Event;
import com.communityeventkit.core.theme.Theme;
import com.communityeventkit.generator.output.OutputGenerator;
import com.communityeventkit.generator.output.Outputs;
import jakarta.enterprise.context.ApplicationScoped;
import java.nio.file.Path;
import java.util.Locale;

/** Long-form markdown description of the event. */
@ApplicationScoped
public class EventDescriptionGenerator implements OutputGenerator {

    @Override
    public String id() {
        return "event-description";
    }

    @Override
    public String fileName() {
        return "event-description.md";
    }

    @Override
    public void generate(Event event, Theme theme, AiProvider ai, Locale locale, Path outputDir) {
        Outputs.write(outputDir, fileName(), ai.generateDescription(event, Messages.of(locale)));
    }
}
