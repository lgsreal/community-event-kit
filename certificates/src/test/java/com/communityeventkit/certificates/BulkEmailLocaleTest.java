package com.communityeventkit.certificates;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.communityeventkit.core.certificate.CertificateConfig;
import com.communityeventkit.core.storage.Storage;
import io.quarkus.mailer.MockMailbox;
import io.quarkus.mailer.Mail;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.authentication.FormAuthConfig;
import jakarta.inject.Inject;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The source project always mailed a pt-BR certificate. Here the administrator's
 * locale drives the PDF and the e-mail body alike.
 */
@QuarkusTest
class BulkEmailLocaleTest {

    private static final FormAuthConfig FORM =
            new FormAuthConfig("/j_security_check", "j_username", "j_password");

    @Inject
    Storage storage;

    @Inject
    MockMailbox mailbox;

    @BeforeEach
    void setUp() {
        mailbox.clear();
        storage.saveConfig(new CertificateConfig("Meetup", LocalDate.of(2026, 8, 26), 3,
                "https://example.org", null, null, "Ada", "Organizer", null, List.of(), true, null));
        storage.saveAttendeesCsv("name,email\nAda Lovelace,ada@example.org\n");
    }

    @Test
    void sendsEnglishWhenEnglishIsSelected() {
        send("en");

        Mail mail = mailbox.getMailsSentTo("ada@example.org").get(0);
        assertEquals("Certificate - Meetup", mail.getSubject());
        assertTrue(mail.getHtml().contains("Certificate of Participation"), mail.getHtml());
        assertEquals("certificate.pdf", mail.getAttachments().get(0).getName());
    }

    @Test
    void sendsPortugueseWhenPortugueseIsSelected() {
        send("pt-BR");

        Mail mail = mailbox.getMailsSentTo("ada@example.org").get(0);
        assertEquals("Certificado - Meetup", mail.getSubject());
        assertEquals("certificado.pdf", mail.getAttachments().get(0).getName());
    }

    private void send(String locale) {
        given().auth().form("admin", "test-admin-password", FORM)
                .formParam("locale", locale)
                .when().post("/admin/send")
                .then().statusCode(200);
    }
}
