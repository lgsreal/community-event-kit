package com.communityeventkit.core.pdf;

import com.communityeventkit.core.certificate.CertificateConfig;
import com.communityeventkit.core.certificate.EventContent;
import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.qr.QrCodes;
import com.communityeventkit.core.storage.Storage;
import com.communityeventkit.core.theme.Theme;
import jakarta.enterprise.context.ApplicationScoped;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Optional;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

/**
 * A4-landscape participation certificate: gold borders, community logo left (or
 * centered when alone), sponsor logo right, attendee name, event details,
 * signature block and a QR code linking back to the event.
 */
@ApplicationScoped
public class CertificateDocument {

    public static final float WIDTH = 841.89f;
    public static final float HEIGHT = 595.28f;

    private static final Color GRAY = new Color(102, 102, 102);
    private static final Color LIGHT_GRAY = new Color(217, 217, 217);

    private final Storage storage;

    public CertificateDocument(Storage storage) {
        this.storage = storage;
    }

    public byte[] render(String attendeeName, CertificateConfig config, Messages messages, Theme theme) {
        Color darkBlue = com.communityeventkit.core.render.Colors.parse(
                theme.colors().primary(), new Color(26, 38, 77));
        Color gold = com.communityeventkit.core.render.Colors.parse(
                theme.colors().secondary(), new Color(191, 153, 51));

        PDFont regular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
        PDFont bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
        PDFont italic = new PDType1Font(Standard14Fonts.FontName.HELVETICA_OBLIQUE);

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(new PDRectangle(WIDTH, HEIGHT));
            document.addPage(page);

            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.setNonStrokingColor(Color.WHITE);
                content.addRect(0, 0, WIDTH, HEIGHT);
                content.fill();

                border(content, gold, 20f, 2f);
                border(content, gold, 30f, 0.5f);

                float logoY = HEIGHT - 120;
                boolean hasSponsor = config.sponsorLogoPath() != null && !config.sponsorLogoPath().isBlank();
                float titleStartY = logoY - 40;

                Optional<PDImageXObject> communityLogo = image(document, config.communityLogoPath(), "community");
                if (communityLogo.isPresent()) {
                    PDImageXObject logo = communityLogo.get();
                    if (hasSponsor) {
                        float[] size = PdfImages.fit(logo.getWidth(), logo.getHeight(), 150, 80);
                        content.drawImage(logo, 80, logoY - size[1] / 2, size[0], size[1]);
                    } else {
                        float[] size = PdfImages.fit(logo.getWidth(), logo.getHeight(), 130, 60);
                        float logoTop = HEIGHT - 45;
                        content.drawImage(logo, (WIDTH - size[0]) / 2, logoTop - size[1], size[0], size[1]);
                        titleStartY = logoTop - size[1] - 40;
                    }
                }

                Optional<PDImageXObject> sponsorLogo = image(document, config.sponsorLogoPath(), "sponsor");
                if (sponsorLogo.isPresent()) {
                    PDImageXObject logo = sponsorLogo.get();
                    float[] size = PdfImages.fit(logo.getWidth(), logo.getHeight(), 150, 80);
                    content.drawImage(logo, WIDTH - 80 - size[0], logoY - size[1] / 2, size[0], size[1]);
                }

                float y = titleStartY;
                content.setNonStrokingColor(darkBlue);
                PdfText.centered(content, bold, 36, WIDTH, y, messages.get("certificate.title"));

                y -= 30;
                content.setNonStrokingColor(gold);
                PdfText.centered(content, regular, 18, WIDTH, y, messages.get("certificate.subtitle"));

                y -= 20;
                line(content, gold, (WIDTH - 200) / 2, y, (WIDTH + 200) / 2, y, 1f);

                y -= 30;
                content.setNonStrokingColor(GRAY);
                PdfText.centered(content, italic, 14, WIDTH, y, messages.get("certificate.certifies"));

                y -= 35;
                content.setNonStrokingColor(darkBlue);
                PdfText.centered(content, bold, 28, WIDTH, y, attendeeName);

                y -= 8;
                float nameWidth = PdfText.width(bold, attendeeName, 28);
                float underline = Math.max(nameWidth + 40, 300);
                line(content, LIGHT_GRAY, (WIDTH - underline) / 2, y, (WIDTH + underline) / 2, y, 0.5f);

                y -= 25;
                content.setNonStrokingColor(GRAY);
                PdfText.centered(content, regular, 13, WIDTH, y, messages.get("certificate.participatedIn"));

                y -= 22;
                content.setNonStrokingColor(darkBlue);
                PdfText.centered(content, bold, 16, WIDTH, y, config.title());

                y -= 22;
                content.setNonStrokingColor(GRAY);
                String onDate = messages.format("certificate.onDate", messages.date(config.date()));
                String duration = messages.format("certificate.duration", hours(config.durationHours()));
                PdfText.centered(content, regular, 13, WIDTH, y, onDate + ", " + duration);

                y = contents(content, config, messages, y, regular, bold, darkBlue);

                y -= 80;
                Optional<PDImageXObject> signature = image(document, config.signaturePath(), "signature");
                if (signature.isPresent()) {
                    PDImageXObject image = signature.get();
                    float[] size = PdfImages.fit(image.getWidth(), image.getHeight(), 200, 70);
                    content.drawImage(image, WIDTH / 2 - size[0] / 2, y, size[0], size[1]);
                }

                y -= 5;
                line(content, GRAY, WIDTH / 2 - 100, y, WIDTH / 2 + 100, y, 0.5f);

                y -= 15;
                content.setNonStrokingColor(darkBlue);
                PdfText.centered(content, regular, 11, WIDTH, y, config.signerName());

                if (config.signerRole() != null && !config.signerRole().isBlank()) {
                    y -= 13;
                    content.setNonStrokingColor(GRAY);
                    PdfText.centered(content, regular, 9, WIDTH, y, config.signerRole());
                }

                eventUrl(document, content, config, messages, regular);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot generate certificate", e);
        }
    }

    private float contents(PDPageContentStream content, CertificateConfig config, Messages messages,
            float startY, PDFont regular, PDFont bold, Color darkBlue) throws IOException {
        List<EventContent> contents = config.validContents();
        if (contents.isEmpty()) {
            return startY;
        }
        String text = String.join("  \u2022  ", contents.stream()
                .map(item -> messages.get(item.type().messageKey()) + ": " + item.title().trim())
                .toList());

        float y = startY - 28;
        content.setNonStrokingColor(darkBlue);
        PdfText.centered(content, bold, 12, WIDTH, y, messages.get("certificate.contentsLabel"));

        y -= 18;
        content.setNonStrokingColor(GRAY);
        for (String line : PdfText.wrap(regular, text, 12, WIDTH - 160)) {
            PdfText.centered(content, regular, 12, WIDTH, y, line);
            y -= 16;
        }
        return y + 16;
    }

    private void eventUrl(PDDocument document, PDPageContentStream content, CertificateConfig config,
            Messages messages, PDFont regular) throws IOException {
        if (config.eventUrl() == null || config.eventUrl().isBlank()) {
            return;
        }
        float size = 8;
        String text = messages.get("certificate.eventLabel") + " " + config.eventUrl();
        float leftMargin = 50;
        float qrSize = 60;
        float qrY = 45;
        content.setNonStrokingColor(GRAY);

        PDImageXObject qr = PdfImages.embed(document, QrCodes.png(config.eventUrl(), 240), "qr");
        boolean drawn = qr != null;
        if (drawn) {
            content.drawImage(qr, leftMargin, qrY, qrSize, qrSize);
        }
        // Beside the QR when there is one, otherwise on the same bottom line.
        float textX = drawn ? leftMargin + qrSize + 10 : leftMargin;
        float textY = drawn ? qrY + qrSize / 2 - size / 2 : qrY;
        PdfText.at(content, regular, size, textX, textY, text);
    }

    private Optional<PDImageXObject> image(PDDocument document, String path, String name) {
        return storage.readUploadedFile(path)
                .map(bytes -> PdfImages.embed(document, bytes, name));
    }

    private void border(PDPageContentStream content, Color color, float margin, float lineWidth)
            throws IOException {
        content.setStrokingColor(color);
        content.setLineWidth(lineWidth);
        content.addRect(margin, margin, WIDTH - 2 * margin, HEIGHT - 2 * margin);
        content.stroke();
    }

    private void line(PDPageContentStream content, Color color, float x1, float y1, float x2, float y2,
            float width) throws IOException {
        content.setStrokingColor(color);
        content.setLineWidth(width);
        content.moveTo(x1, y1);
        content.lineTo(x2, y2);
        content.stroke();
    }

    /** Formats hours without a trailing ".0". */
    public static String hours(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
    }
}
