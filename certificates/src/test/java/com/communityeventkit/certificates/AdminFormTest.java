package com.communityeventkit.certificates;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

import com.communityeventkit.core.storage.Storage;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.authentication.FormAuthConfig;
import jakarta.inject.Inject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/** The admin page has to work on an untouched installation and reject bad input. */
@QuarkusTest
class AdminFormTest {

    private static final FormAuthConfig FORM = new FormAuthConfig("/j_security_check", "j_username", "j_password");

    @Inject
    Storage storage;

    @Test
    void theConfigurationPageRendersBeforeAnyEventExists() throws IOException {
        deleteConfig();

        given().auth().form("admin", "test-admin-password", FORM)
                .when().get("/admin")
                .then().statusCode(200)
                .body(containsString("name=\"requireCsvCheck\" checked"))
                .body(not(containsString("!certificate.signerName!")))
                .body(not(containsString("!certificate.signerRole!")));
    }

    @Test
    void aCsvWithoutTheExpectedColumnsIsReported() {
        given().auth().form("admin", "test-admin-password", FORM)
                .multiPart("csv", "attendees.csv", "foo,bar\n1,2\n".getBytes(), "text/csv")
                .multiPart("locale", "en")
                .when().post("/admin/attendees")
                .then().statusCode(200).body(containsString("could not be read"));
    }

    @Test
    void anUnparseableDateIsReported() {
        given().auth().form("admin", "test-admin-password", FORM)
                .multiPart("title", "Cloud Day")
                .multiPart("date", "26/08/2026")
                .multiPart("durationHours", "4")
                .multiPart("locale", "en")
                .when().post("/admin/config")
                .then().statusCode(200).body(containsString("Invalid date"));
    }

    private void deleteConfig() throws IOException {
        Path config = storage.resolve("config.json");
        Files.deleteIfExists(config);
    }
}
