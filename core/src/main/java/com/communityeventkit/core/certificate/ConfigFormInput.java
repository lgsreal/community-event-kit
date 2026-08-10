package com.communityeventkit.core.certificate;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Turns the loosely typed admin form into a {@link CertificateConfig}. Browsers
 * send strings for everything, so the tolerances (comma decimals, blank fields)
 * live here rather than in the web layer.
 */
public final class ConfigFormInput {

    private ConfigFormInput() {
    }

    /** Thrown when a field cannot be interpreted; the message is a bundle key. */
    public static class InvalidInput extends RuntimeException {

        private final String messageKey;

        public InvalidInput(String messageKey) {
            super(messageKey);
            this.messageKey = messageKey;
        }

        public String messageKey() {
            return messageKey;
        }
    }

    public static LocalDate date(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new InvalidInput("admin.invalidDate");
        }
    }

    /** Accepts both {@code 3.5} and the comma form typed in pt-BR locales. */
    public static double hours(String value) {
        if (value == null || value.isBlank()) {
            return 0;
        }
        try {
            return Double.parseDouble(value.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Keeps the filled rows only, pairing each title with its type. */
    public static List<EventContent> contents(List<String> types, List<String> titles) {
        List<EventContent> contents = new ArrayList<>();
        if (types == null || titles == null) {
            return contents;
        }
        for (int i = 0; i < titles.size(); i++) {
            String title = titles.get(i);
            if (title != null && !title.isBlank()) {
                contents.add(new EventContent(
                        ContentType.from(i < types.size() ? types.get(i) : null), title.trim()));
            }
        }
        return contents;
    }
}
