package com.communityeventkit.core.render;

import com.communityeventkit.core.layout.Box;
import com.communityeventkit.core.layout.Component;
import com.communityeventkit.core.layout.LayoutPlan;
import com.communityeventkit.core.model.Presenter;
import com.communityeventkit.core.qr.QrCodes;
import com.communityeventkit.core.theme.Theme;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Dependency-free PNG renderer. It is deterministic and always available, so
 * the CLI and the admin UI produce identical bytes without a browser.
 */
public class Java2DRenderer implements Renderer {

    public static final String ID = "java2d";

    private static final int MIN_FONT_SIZE = 8;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public byte[] render(LayoutPlan plan, Theme theme) {
        BufferedImage image = new BufferedImage(
                plan.target().width(), plan.target().height(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            paint(g, plan, theme);
        } finally {
            g.dispose();
        }
        return toPng(image);
    }

    private void paint(Graphics2D g, LayoutPlan plan, Theme theme) {
        Color background = Colors.parse(theme.colors().background(), Color.WHITE);
        Color primary = Colors.parse(theme.colors().primary(), new Color(0x1a264d));
        Color secondary = Colors.parse(theme.colors().secondary(), new Color(0xbf9933));
        Color muted = Colors.parse(theme.colors().muted(), Color.GRAY);
        int radius = theme.decorations() == null ? 16 : theme.decorations().cornerRadius();

        g.setColor(background);
        g.fillRect(0, 0, plan.target().width(), plan.target().height());

        g.setColor(secondary);
        g.fillRect(0, 0, plan.target().width(), Math.max(6, plan.target().height() / 120));

        for (Component component : plan.components()) {
            switch (component) {
                case Component.Header header -> {
                    drawText(g, header.title(), header.box().band(0, 0.68), primary,
                            fontSize(header.box(), 0.34), Font.BOLD);
                    drawText(g, header.subtitle(), header.box().band(0.70, 1), secondary,
                            fontSize(header.box(), 0.18), Font.PLAIN);
                }
                case Component.DateBadge badge -> {
                    g.setColor(primary);
                    g.fill(rounded(badge.box(), radius));
                    String text = badge.time() == null || badge.time().isBlank()
                            ? badge.date()
                            : badge.date() + " - " + badge.time();
                    drawText(g, text, badge.box().inset(badge.box().height() * 0.18), background,
                            fontSize(badge.box(), 0.45), Font.BOLD);
                }
                case Component.SpeakerCard card -> {
                    card(g, card.box(), radius, primary, secondary);
                    String presenter = card.presenter() == null ? "" : card.presenter().name();
                    cardText(g, card.box(), presenter, card.talkTitle(), subtitle(card.role(), card.company()),
                            primary, secondary, muted);
                }
                case Component.SpeakerPairCard card -> {
                    card(g, card.box(), radius, primary, secondary);
                    cardText(g, card.box(), names(card.presenters()), card.talkTitle(), null,
                            primary, secondary, muted);
                }
                case Component.PanelCard card -> {
                    card(g, card.box(), radius, primary, secondary);
                    cardText(g, card.box(), names(card.presenters()), card.talkTitle(), null,
                            primary, secondary, muted);
                }
                case Component.Footer footer ->
                        drawText(g, footer.text(), footer.box(), muted, fontSize(footer.box(), 0.32), Font.PLAIN);
                case Component.OrgLogos logos ->
                        drawText(g, logos.organization(), logos.box(), secondary,
                                fontSize(logos.box(), 0.20), Font.BOLD);
                case Component.SponsorStrip strip -> {
                    if (!strip.logos().isEmpty()) {
                        drawText(g, String.join("  ", strip.logos()), strip.box(), muted,
                                fontSize(strip.box(), 0.5), Font.PLAIN);
                    }
                }
                case Component.QrCode qr -> drawQr(g, qr);
            }
        }
    }

    private void drawQr(Graphics2D g, Component.QrCode qr) {
        try {
            byte[] png = QrCodes.png(qr.content(), (int) Math.round(qr.box().width()));
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(png));
            if (image != null) {
                g.drawImage(image, (int) qr.box().x(), (int) qr.box().y(),
                        (int) qr.box().width(), (int) qr.box().height(), null);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot draw QR code", e);
        }
    }

    private void card(Graphics2D g, Box box, int radius, Color primary, Color secondary) {
        g.setColor(new Color(primary.getRed(), primary.getGreen(), primary.getBlue(), 18));
        g.fill(rounded(box, radius));
        g.setColor(secondary);
        g.setStroke(new BasicStroke(2f));
        g.draw(rounded(box, radius));
    }

    private void cardText(Graphics2D g, Box box, String name, String title, String subtitle,
            Color primary, Color secondary, Color muted) {
        Box inner = box.inset(Math.min(box.width(), box.height()) * 0.08);
        boolean hasSubtitle = subtitle != null && !subtitle.isBlank();
        drawText(g, name, inner.band(0, hasSubtitle ? 0.38 : 0.45), primary,
                fontSize(inner, 0.26), Font.BOLD);
        drawText(g, title, inner.band(hasSubtitle ? 0.40 : 0.47, hasSubtitle ? 0.72 : 1), secondary,
                fontSize(inner, 0.20), Font.PLAIN);
        if (hasSubtitle) {
            drawText(g, subtitle, inner.band(0.74, 1), muted, fontSize(inner, 0.16), Font.PLAIN);
        }
    }

    /**
     * Draws the text centred in its box, shrinking the font until every wrapped
     * line fits: banner boxes are small on wide, short canvases.
     */
    private void drawText(Graphics2D g, String text, Box box, Color color, int size, int style) {
        if (text == null || text.isBlank() || box.width() <= 0 || box.height() <= 0) {
            return;
        }
        g.setColor(color);
        for (int candidate = Math.max(size, MIN_FONT_SIZE); candidate >= MIN_FONT_SIZE; candidate--) {
            g.setFont(new Font(Font.SANS_SERIF, style, candidate));
            List<String> lines = wrap(g, text, box.width());
            int lineHeight = g.getFontMetrics().getHeight();
            boolean fits = lines.size() * lineHeight <= box.height()
                    && lines.stream().allMatch(line -> g.getFontMetrics().stringWidth(line) <= box.width());
            if (fits || candidate == MIN_FONT_SIZE) {
                draw(g, lines, box, lineHeight);
                return;
            }
        }
    }

    private void draw(Graphics2D g, List<String> lines, Box box, int lineHeight) {
        double blockHeight = lines.size() * lineHeight;
        int y = (int) Math.round(box.centerY() - blockHeight / 2) + g.getFontMetrics().getAscent();
        for (String line : lines) {
            int width = g.getFontMetrics().stringWidth(line);
            g.drawString(line, (int) Math.round(box.centerX() - width / 2.0), y);
            y += lineHeight;
        }
    }

    private List<String> wrap(Graphics2D g, String text, double maxWidth) {
        List<String> lines = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String word : text.split(" ")) {
            String candidate = current.isEmpty() ? word : current + " " + word;
            if (g.getFontMetrics().stringWidth(candidate) > maxWidth && !current.isEmpty()) {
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

    private static String names(List<Presenter> presenters) {
        return String.join(" & ", presenters.stream().map(Presenter::name).toList());
    }

    private static String subtitle(String role, String company) {
        if (role == null || role.isBlank()) {
            return company;
        }
        return company == null || company.isBlank() ? role : role + " @ " + company;
    }

    private static RoundRectangle2D.Double rounded(Box box, int radius) {
        return new RoundRectangle2D.Double(box.x(), box.y(), box.width(), box.height(), radius, radius);
    }

    private static int fontSize(Box box, double fraction) {
        return (int) Math.round(box.height() * fraction);
    }

    private static byte[] toPng(BufferedImage image) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            ImageIO.write(image, "png", out);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot encode PNG", e);
        }
        return out.toByteArray();
    }
}
