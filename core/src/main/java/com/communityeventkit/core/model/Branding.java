package com.communityeventkit.core.model;

/** Community identity applied to generated assets. */
public record Branding(
        String organization,
        String logo,
        String sponsorLogo,
        String theme) {

    public String themeOrDefault() {
        return theme == null || theme.isBlank() ? "minimal" : theme;
    }
}
