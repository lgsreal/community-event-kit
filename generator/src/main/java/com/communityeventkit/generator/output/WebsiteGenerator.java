package com.communityeventkit.generator.output;

import com.communityeventkit.core.ai.AiProvider;
import com.communityeventkit.core.model.Event;
import com.communityeventkit.core.theme.Theme;
import com.communityeventkit.core.text.Html;
import jakarta.enterprise.context.ApplicationScoped;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Placeholder for the full event microsite. Only opted into explicitly
 * ({@code --website}) until the real templates land.
 */
@ApplicationScoped
public class WebsiteGenerator implements OutputGenerator {

    @Override
    public String id() {
        return "website";
    }

    @Override
    public String fileName() {
        return "website.html";
    }

    @Override
    public boolean enabledByDefault() {
        return false;
    }

    @Override
    public void generate(Event event, Theme theme, AiProvider ai, Locale locale, Path outputDir) {
        String safeTitle = Html.escape(event.title());
        // TODO: render a full microsite (hero, agenda, speakers, registration) from the layout plan.
        Outputs.write(outputDir, fileName(), """
                <!doctype html>
                <html lang="%s">
                  <head><meta charset="utf-8"><title>%s</title></head>
                  <body><h1>%s</h1><p>Website output is not implemented yet.</p></body>
                </html>
                """.formatted(locale.toLanguageTag(), safeTitle, safeTitle));
    }
}
