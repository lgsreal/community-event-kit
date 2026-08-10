package com.communityeventkit.core.certificate;

/** Kind of content presented at the event, shown on the certificate. */
public enum ContentType {
    PALESTRA,
    PAINEL,
    WORKSHOP,
    MESA_REDONDA,
    MENTORIA;

    public String messageKey() {
        return "contentType." + name().toLowerCase();
    }

    public static ContentType from(String value) {
        if (value == null || value.isBlank()) {
            return PALESTRA;
        }
        return ContentType.valueOf(value.trim().toUpperCase().replace('-', '_'));
    }
}
