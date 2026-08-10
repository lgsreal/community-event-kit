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

/** Announcement copy for LinkedIn. */
@ApplicationScoped
public class LinkedInPostGenerator implements OutputGenerator {

    @Override
    public String id() {
        return "linkedin-post";
    }

    @Override
    public String fileName() {
        return "linkedin-post.md";
    }

    @Override
    public void generate(Event event, Theme theme, AiProvider ai, Locale locale, Path outputDir) {
        Outputs.write(outputDir, fileName(), ai.generateLinkedInPost(event, Messages.of(locale)));
    }
}
