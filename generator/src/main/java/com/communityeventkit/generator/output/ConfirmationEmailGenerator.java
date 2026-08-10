package com.communityeventkit.generator.output;

import com.communityeventkit.core.ai.AiProvider;
import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.model.Event;
import com.communityeventkit.core.text.Html;
import com.communityeventkit.core.theme.Theme;
import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import jakarta.enterprise.context.ApplicationScoped;
import java.nio.file.Path;
import java.util.Locale;

/** Localized HTML sent to attendees when they register. */
@ApplicationScoped
public class ConfirmationEmailGenerator implements OutputGenerator {

    private final Template template;

    public ConfirmationEmailGenerator(@Location("outputs/confirmation-email.html") Template template) {
        this.template = template;
    }

    @Override
    public String id() {
        return "confirmation-email";
    }

    @Override
    public String fileName() {
        return "confirmation-email.html";
    }

    @Override
    public void generate(Event event, Theme theme, AiProvider ai, Locale locale, Path outputDir) {
        Messages messages = Messages.of(locale);
        String html = template
                .data("event", event)
                .data("theme", theme)
                .data("msg", messages)
                .data("safeTitle", Html.escape(event.title()))
                .data("date", messages.date(event.date()))
                .render();
        Outputs.write(outputDir, fileName(), html);
    }
}
