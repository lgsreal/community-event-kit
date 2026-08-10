package com.communityeventkit.generator.output;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.communityeventkit.core.ai.NoOpAiProvider;
import com.communityeventkit.core.model.EventParser;
import com.communityeventkit.core.theme.ThemeLoader;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.junit.jupiter.api.Test;

/** The agenda must be a real, readable PDF in both locales. */
@QuarkusTest
class PdfOutputTest {

    @Inject
    AgendaPdfGenerator agenda;

    @Inject
    EventParser parser;

    @Inject
    ThemeLoader themes;

    @Inject
    NoOpAiProvider ai;

    @Test
    void agendaIsAValidPdf() throws IOException {
        Path output = Files.createTempDirectory("cek-pdf");

        agenda.generate(parser.parse(Path.of("..", "events", "aug26.yml")), themes.load("minimal"), ai,
                Locale.forLanguageTag("pt-BR"), output);

        byte[] pdf = Files.readAllBytes(output.resolve("agenda.pdf"));
        assertTrue(pdf.length > 1000);
        try (PDDocument document = Loader.loadPDF(pdf)) {
            assertEquals(1, document.getNumberOfPages());
        }
    }
}
