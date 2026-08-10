package com.communityeventkit.core.pdf;

import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.model.Event;
import com.communityeventkit.core.model.Talk;
import com.communityeventkit.core.qr.QrCodes;
import com.communityeventkit.core.theme.Theme;
import jakarta.enterprise.context.ApplicationScoped;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

/** One-page A4 agenda listing every talk and its presenters. */
@ApplicationScoped
public class AgendaDocument {

    private static final float MARGIN = 56;

    public byte[] render(Event event, Messages messages, Theme theme) {
        Color primary = com.communityeventkit.core.render.Colors.parse(
                theme.colors().primary(), new Color(26, 38, 77));
        Color secondary = com.communityeventkit.core.render.Colors.parse(
                theme.colors().secondary(), new Color(191, 153, 51));
        Color muted = com.communityeventkit.core.render.Colors.parse(
                theme.colors().muted(), new Color(102, 102, 102));

        PDFont regular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
        PDFont bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            float width = PDRectangle.A4.getWidth();
            float y = PDRectangle.A4.getHeight() - MARGIN;

            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.setNonStrokingColor(primary);
                PdfText.at(content, bold, 22, MARGIN, y, event.title());

                y -= 22;
                content.setNonStrokingColor(muted);
                String when = messages.date(event.date())
                        + (event.time() == null || event.time().isBlank() ? "" : " - " + event.time());
                PdfText.at(content, regular, 12, MARGIN, y, when);

                if (event.location() != null) {
                    y -= 16;
                    PdfText.at(content, regular, 12, MARGIN, y, event.location().oneLine());
                }

                y -= 28;
                content.setStrokingColor(secondary);
                content.setLineWidth(1.5f);
                content.moveTo(MARGIN, y);
                content.lineTo(width - MARGIN, y);
                content.stroke();

                y -= 28;
                content.setNonStrokingColor(primary);
                PdfText.at(content, bold, 14, MARGIN, y, messages.get("agenda.title"));

                for (Talk talk : event.talks()) {
                    y -= 26;
                    content.setNonStrokingColor(primary);
                    for (String line : PdfText.wrap(bold, talk.title(), 12, width - 2 * MARGIN)) {
                        PdfText.at(content, bold, 12, MARGIN, y, line);
                        y -= 15;
                    }
                    content.setNonStrokingColor(muted);
                    PdfText.at(content, regular, 11, MARGIN, y, presenterLine(talk));
                }

                if (event.registrationUrl() != null && !event.registrationUrl().isBlank()) {
                    PDImageXObject qr = PdfImages.embed(document,
                            QrCodes.png(event.registrationUrl(), 240), "qr");
                    if (qr != null) {
                        content.drawImage(qr, width - MARGIN - 80, MARGIN, 80, 80);
                    }
                    content.setNonStrokingColor(muted);
                    PdfText.at(content, regular, 9, MARGIN, MARGIN + 10,
                            messages.format("agenda.register", event.registrationUrl()));
                }
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot generate agenda", e);
        }
    }

    private static String presenterLine(Talk talk) {
        StringBuilder line = new StringBuilder(talk.presenterNames());
        if (talk.role() != null && !talk.role().isBlank()) {
            line.append(" - ").append(talk.role());
        }
        if (talk.company() != null && !talk.company().isBlank()) {
            line.append(" @ ").append(talk.company());
        }
        return line.toString();
    }
}
