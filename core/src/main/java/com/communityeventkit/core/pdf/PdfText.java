package com.communityeventkit.core.pdf;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;

/** Text helpers shared by the certificate and agenda documents. */
public final class PdfText {

    private PdfText() {
    }

    public static float width(PDFont font, String text, float size) {
        try {
            return font.getStringWidth(sanitize(text)) / 1000 * size;
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot measure text", e);
        }
    }

    public static void at(PDPageContentStream content, PDFont font, float size, float x, float y, String text) {
        try {
            content.beginText();
            content.setFont(font, size);
            content.newLineAtOffset(x, y);
            content.showText(sanitize(text));
            content.endText();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot draw text", e);
        }
    }

    public static void centered(PDPageContentStream content, PDFont font, float size,
            float pageWidth, float y, String text) {
        at(content, font, size, (pageWidth - width(font, text, size)) / 2, y, text);
    }

    /** Greedy word wrap; returns the lines that fit within {@code maxWidth}. */
    public static List<String> wrap(PDFont font, String text, float size, float maxWidth) {
        List<String> lines = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String word : sanitize(text).split(" ")) {
            String candidate = current.isEmpty() ? word : current + " " + word;
            if (width(font, candidate, size) > maxWidth && !current.isEmpty()) {
                lines.add(current.toString());
                current = new StringBuilder(word);
            } else {
                current = new StringBuilder(candidate);
            }
        }
        if (!current.isEmpty()) {
            lines.add(current.toString());
        }
        return lines;
    }

    /** Drops characters the standard 14 fonts cannot encode. */
    public static String sanitize(String text) {
        if (text == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(text.length());
        for (char c : text.toCharArray()) {
            if (c == '\n' || c == '\r' || c == '\t') {
                out.append(' ');
            } else if (isEncodable(c)) {
                out.append(c);
            } else {
                out.append('?');
            }
        }
        return out.toString();
    }

    private static boolean isEncodable(char c) {
        boolean printableLatin1 = c >= 32 && c <= 126 || c >= 160 && c <= 255;
        return printableLatin1 || c == '\u2022' || c == '\u2013' || c == '\u2014';
    }
}
