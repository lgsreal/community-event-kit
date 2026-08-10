package com.communityeventkit.certificates;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

/** Attendees never authenticate; administrators always do. */
@QuarkusTest
class AdminSecurityTest {

    @Test
    void publicPagesNeedNoLogin() {
        given().when().get("/").then().statusCode(200);
    }

    @Test
    void adminIsProtected() {
        given().redirects().follow(false)
                .when().get("/admin")
                .then().statusCode(302).header("location", containsString("/login"));
    }

    @Test
    void bulkSendIsProtected() {
        given().redirects().follow(false)
                .formParam("locale", "en")
                .when().post("/admin/send")
                .then().statusCode(302);
    }
}
