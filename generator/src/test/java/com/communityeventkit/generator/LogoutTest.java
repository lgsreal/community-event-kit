package com.communityeventkit.generator;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.filter.session.SessionFilter;
import org.junit.jupiter.api.Test;

/** The logout button in the admin page must actually end the session. */
@QuarkusTest
class LogoutTest {

    @Test
    void loggingOutSendsTheNextRequestBackToTheLoginPage() {
        SessionFilter session = new SessionFilter();

        given().filter(session).auth().form("admin", "test-admin-password", TestAuth.FORM)
                .when().get("/admin")
                .then().statusCode(200);

        given().filter(session).redirects().follow(false)
                .when().post("/logout")
                .then().statusCode(303);

        given().filter(session).redirects().follow(false)
                .when().get("/admin")
                .then().statusCode(302).header("location", containsString("/login"));
    }
}
