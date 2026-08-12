package com.communityeventkit.certificates;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

import com.communityeventkit.certificates.web.DownloadRateLimiter;
import com.communityeventkit.core.certificate.CertificateConfig;
import com.communityeventkit.core.storage.Storage;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The public download is gated by the CSV or by the shared keyword, never both. */
@QuarkusTest
class PortalGatingTest {

    @Inject
    Storage storage;

    @Inject
    DownloadRateLimiter rateLimiter;

    @BeforeEach
    void setUp() {
        rateLimiter.clear();
    }

    @Test
    void csvModeAcceptsOnlyKnownAttendees() {
        configure(true, null);
        storage.saveAttendeesCsv("name,email\nAda Lovelace,ada@example.org\n");

        given().formParam("email", "ada@example.org").formParam("lang", "pt-BR")
                .when().post("/certificate")
                .then().statusCode(200).contentType("application/pdf");

        given().formParam("email", "ghost@example.org").formParam("lang", "pt-BR")
                .when().post("/certificate")
                .then().statusCode(400).body(containsString("Verifique os dados"));
    }

    @Test
    void keywordModeIgnoresTheCsvAndComparesCaseInsensitively() {
        configure(false, "CloudNative");
        storage.saveAttendeesCsv("name,email\nAda Lovelace,ada@example.org\n");

        given().formParam("name", "Someone Else").formParam("keyword", "cloudnative").formParam("lang", "en")
                .when().post("/certificate")
                .then().statusCode(200).contentType("application/pdf");

        given().formParam("name", "Someone Else").formParam("keyword", "wrong").formParam("lang", "en")
                .when().post("/certificate")
                .then().statusCode(400).body(containsString("We could not process"));
    }

    @Test
    void keywordModeRefusesNamesThatWouldEndUpPrintedOnThePdf() {
        configure(false, "CloudNative");

        given().formParam("name", "A".repeat(200)).formParam("keyword", "CloudNative").formParam("lang", "en")
                .when().post("/certificate")
                .then().statusCode(400).body(containsString("We could not process"));

        given().formParam("name", "Ada\u0007Lovelace").formParam("keyword", "CloudNative").formParam("lang", "en")
                .when().post("/certificate")
                .then().statusCode(400).body(containsString("We could not process"));
    }

    @Test
    void portalPageShowsTheConfiguredEvent() {
        configure(true, null);

        given().when().get("/?lang=en")
                .then().statusCode(200).body(containsString("Meetup"), containsString("Get Your Certificate"));
    }

    private void configure(boolean requireCsvCheck, String keyword) {
        storage.saveConfig(new CertificateConfig("Meetup", LocalDate.of(2026, 8, 26), 3,
                "https://example.org", null, null, "Ada", "Organizer", null,
                List.of(), requireCsvCheck, keyword));
    }
}
