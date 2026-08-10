package com.communityeventkit.core.i18n;

import io.quarkus.qute.TemplateExtension;
import java.time.LocalDate;

/**
 * Makes the bundle usable from Qute templates: {@code {msgs.get('portal.title')}}.
 */
@TemplateExtension(namespace = "cek")
public class MessageResolvers {

    private MessageResolvers() {
    }

    public static Messages messages(String languageTag) {
        return Messages.of(languageTag);
    }

    public static String date(LocalDate date, String languageTag) {
        return Messages.of(languageTag).date(date);
    }
}
