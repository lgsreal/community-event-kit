package com.communityeventkit.core.i18n;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;
import org.junit.jupiter.api.Test;

class MessagesTest {

    @Test
    void resolvesBothLocales() {
        assertEquals("CERTIFICADO", Messages.of("pt-BR").get("certificate.title"));
        assertEquals("CERTIFICATE", Messages.of("en").get("certificate.title"));
    }

    @Test
    void localizesDates() {
        LocalDate date = LocalDate.of(2026, 8, 26);

        assertEquals("26 de agosto de 2026", Messages.of("pt-BR").date(date));
        assertEquals("August 26, 2026", Messages.of("en").date(date));
    }

    @Test
    void formatsArguments() {
        assertTrue(Messages.of("en").format("certificate.onDate", "August 26, 2026").contains("August 26, 2026"));
        assertNotEquals(
                Messages.of("en").get("portal.downloadButton"),
                Messages.of("pt-BR").get("portal.downloadButton"));
    }

    @Test
    void unknownTagFallsBackToDefault() {
        assertEquals(Messages.PT_BR, Messages.toLocale("fr"));
        assertEquals(Messages.PT_BR, Messages.toLocale(null));
        assertEquals(Messages.EN, Messages.toLocale("en_US"));
    }

    @Test
    void bothBundlesDefineTheSameKeys() {
        List<String> pt = keys("messages/msg_pt_BR.properties");
        List<String> en = keys("messages/msg_en.properties");

        assertEquals(pt.stream().filter(key -> !en.contains(key)).toList(), List.of(),
                "keys missing from the English bundle");
        assertEquals(en.stream().filter(key -> !pt.contains(key)).toList(), List.of(),
                "keys missing from the Portuguese bundle");
    }

    private static List<String> keys(String resource) {
        try (var in = MessagesTest.class.getClassLoader().getResourceAsStream(resource)) {
            ResourceBundle bundle = new PropertyResourceBundle(in);
            return bundle.keySet().stream().sorted().toList();
        } catch (Exception e) {
            throw new IllegalStateException("Cannot read " + resource, e);
        }
    }
}
