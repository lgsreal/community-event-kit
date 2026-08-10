package com.communityeventkit.core.certificate;

import java.util.ArrayList;
import java.util.List;

/**
 * The admin configuration form as the page needs it: never null, so the
 * template renders values instead of asking whether an event exists yet.
 */
public record ConfigForm(
        String title,
        String date,
        String durationHours,
        String eventUrl,
        String signerName,
        String signerRole,
        String eventKeyword,
        boolean requireCsvCheck,
        List<EventContent> contentSlots) {

    /** Editable content rows shown even when the event has fewer. */
    public static final int CONTENT_SLOTS = 5;

    public static ConfigForm of(CertificateConfig config) {
        if (config == null) {
            return new ConfigForm("", "", "", "", "", "", "", true, slots(List.of()));
        }
        return new ConfigForm(
                text(config.title()),
                config.date() == null ? "" : config.date().toString(),
                config.durationHours() == 0 ? "" : trimZero(config.durationHours()),
                text(config.eventUrl()),
                text(config.signerName()),
                text(config.signerRole()),
                text(config.eventKeyword()),
                config.requireCsvCheck(),
                slots(config.validContents()));
    }

    private static List<EventContent> slots(List<EventContent> configured) {
        List<EventContent> slots = new ArrayList<>(configured);
        while (slots.size() < CONTENT_SLOTS) {
            slots.add(new EventContent(ContentType.PALESTRA, ""));
        }
        return List.copyOf(slots);
    }

    private static String trimZero(double hours) {
        return hours == Math.rint(hours) ? String.valueOf((long) hours) : String.valueOf(hours);
    }

    private static String text(String value) {
        return value == null ? "" : value;
    }
}
