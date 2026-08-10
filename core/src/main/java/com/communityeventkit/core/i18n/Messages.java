package com.communityeventkit.core.i18n;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Every user-facing string resolves here. Backed by {@code messages/msg*.properties}
 * so the bundle is shared by the CLI, the admin UI, the public portal and the
 * PDF primitives.
 */
public final class Messages {

    public static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    public static final Locale EN = Locale.ENGLISH;
    public static final Locale DEFAULT = PT_BR;

    private static final String BUNDLE = "messages.msg";

    private final Locale locale;
    private final ResourceBundle bundle;

    private Messages(Locale locale) {
        this.locale = locale;
        this.bundle = ResourceBundle.getBundle(BUNDLE, locale);
    }

    public static Messages of(Locale locale) {
        return new Messages(locale == null ? DEFAULT : locale);
    }

    /** Accepts {@code pt-BR}, {@code pt_BR} or {@code en}; unknown tags fall back to pt-BR. */
    public static Messages of(String languageTag) {
        return of(toLocale(languageTag));
    }

    public static Locale toLocale(String languageTag) {
        if (languageTag == null || languageTag.isBlank()) {
            return DEFAULT;
        }
        Locale parsed = Locale.forLanguageTag(languageTag.replace('_', '-'));
        return "en".equals(parsed.getLanguage()) ? EN : PT_BR;
    }

    public Locale locale() {
        return locale;
    }

    public String tag() {
        return locale.toLanguageTag();
    }

    public String get(String key) {
        try {
            return bundle.getString(key);
        } catch (MissingResourceException e) {
            return "!" + key + "!";
        }
    }

    public String format(String key, Object... arguments) {
        return new MessageFormat(get(key), locale).format(arguments);
    }

    /** Long localized date, e.g. "26 de agosto de 2026" / "August 26, 2026". */
    public String date(LocalDate date) {
        return date == null ? "" : DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)
                .withLocale(locale)
                .format(date);
    }
}
