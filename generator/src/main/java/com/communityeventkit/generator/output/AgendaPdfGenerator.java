package com.communityeventkit.generator.output;

import com.communityeventkit.core.ai.AiProvider;
import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.model.Event;
import com.communityeventkit.core.pdf.AgendaDocument;
import com.communityeventkit.core.theme.Theme;
import jakarta.enterprise.context.ApplicationScoped;
import java.nio.file.Path;
import java.util.Locale;

/** Printable agenda. */
@ApplicationScoped
public class AgendaPdfGenerator implements OutputGenerator {

    private final AgendaDocument agenda;

    public AgendaPdfGenerator(AgendaDocument agenda) {
        this.agenda = agenda;
    }

    @Override
    public String id() {
        return "agenda";
    }

    @Override
    public String fileName() {
        return "agenda.pdf";
    }

    @Override
    public void generate(Event event, Theme theme, AiProvider ai, Locale locale, Path outputDir) {
        Outputs.write(outputDir, fileName(), agenda.render(event, Messages.of(locale), theme));
    }
}
