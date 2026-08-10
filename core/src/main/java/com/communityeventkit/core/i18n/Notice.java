package com.communityeventkit.core.i18n;

/** A localized message shown back to the user, and whether it reports a failure. */
public record Notice(String text, boolean error) {

    public static Notice ok(String text) {
        return new Notice(text, false);
    }

    public static Notice error(String text) {
        return new Notice(text, true);
    }
}
