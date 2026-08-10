package com.communityeventkit.core.theme;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Immutable visual identity applied by renderers. Themes never make layout
 * decisions; they only describe how components look.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Theme(
        String name,
        Colors colors,
        Typography typography,
        Spacing spacing,
        Decorations decorations) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Colors(
            String primary,
            String secondary,
            String accent,
            String background,
            String text,
            String muted) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Typography(String headingFont, String bodyFont, int baseSize, int headingSize) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Spacing(int unit, int padding, int gap) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Decorations(int cornerRadius, String shadow, String backgroundImage) {
    }

    /**
     * Palette inherited from the certificate project: dark blue text on white
     * with gold accents.
     */
    public static Theme fallback() {
        return new Theme(
                "minimal",
                new Colors("#1a264d", "#bf9933", "#1a264d", "#ffffff", "#1a264d", "#666666"),
                new Typography("Helvetica", "Helvetica", 16, 48),
                new Spacing(8, 48, 24),
                new Decorations(16, "none", null));
    }
}
