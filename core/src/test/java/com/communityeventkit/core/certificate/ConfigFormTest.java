package com.communityeventkit.core.certificate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The admin form must render before any event exists. */
class ConfigFormTest {

    @Test
    void anEmptyPortalStillHasAForm() {
        ConfigForm form = ConfigForm.of(null);

        assertEquals("", form.title());
        assertEquals("", form.date());
        assertTrue(form.requireCsvCheck());
        assertEquals(ConfigForm.CONTENT_SLOTS, form.contentSlots().size());
    }

    @Test
    void aConfiguredEventFillsTheForm() {
        CertificateConfig config = new CertificateConfig("Cloud Day", LocalDate.of(2026, 8, 26), 4,
                "https://example.org", null, null, "Ada", "Organiser", null,
                List.of(new EventContent(ContentType.PALESTRA, "Serverless")), false, "keyword");

        ConfigForm form = ConfigForm.of(config);

        assertEquals("Cloud Day", form.title());
        assertEquals("2026-08-26", form.date());
        assertEquals("4", form.durationHours());
        assertEquals("keyword", form.eventKeyword());
        assertEquals(ConfigForm.CONTENT_SLOTS, form.contentSlots().size());
        assertEquals("Serverless", form.contentSlots().get(0).title());
    }

    @Test
    void hoursAcceptBothDecimalSeparators() {
        assertEquals(3.5, ConfigFormInput.hours("3,5"));
        assertEquals(3.5, ConfigFormInput.hours("3.5"));
        assertEquals(0, ConfigFormInput.hours(""));
        assertEquals(0, ConfigFormInput.hours("many"));
    }

    @Test
    void anUnparseableDateIsReportedAsABundleKey() {
        ConfigFormInput.InvalidInput failure =
                assertThrows(ConfigFormInput.InvalidInput.class, () -> ConfigFormInput.date("26/08/2026"));

        assertEquals("admin.invalidDate", failure.messageKey());
    }

    @Test
    void onlyFilledContentRowsAreKept() {
        List<EventContent> contents = ConfigFormInput.contents(
                List.of("PALESTRA", "PAINEL", "WORKSHOP"), List.of("Talk", "", "  Workshop  "));

        assertEquals(2, contents.size());
        assertEquals("Talk", contents.get(0).title());
        assertEquals("Workshop", contents.get(1).title());
        assertEquals(ContentType.WORKSHOP, contents.get(1).type());
    }
}
