package com.communityeventkit.core.text;

/**
 * Minimal, allocation-conscious HTML escaping for dynamic text that is
 * intentionally composed into an HTML document.
 */
public final class Html {

    private Html() {
    }

    /** Escapes {@code < > & " '} for use inside HTML element content and attributes. */
    public static String escape(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        StringBuilder builder = null;
        int last = 0;
        for (int i = 0; i < value.length(); i++) {
            String replacement = switch (value.charAt(i)) {
                case '&' -> "&amp;";
                case '<' -> "&lt;";
                case '>' -> "&gt;";
                case '"' -> "&quot;";
                case '\'' -> "&#39;";
                default -> null;
            };
            if (replacement != null) {
                if (builder == null) {
                    builder = new StringBuilder(value.length() + 16);
                }
                builder.append(value, last, i).append(replacement);
                last = i + 1;
            }
        }
        if (builder == null) {
            return value;
        }
        builder.append(value, last, value.length());
        return builder.toString();
    }
}
