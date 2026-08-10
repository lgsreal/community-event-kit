package com.communityeventkit.certificates;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.authentication.FormAuthConfig;
import io.restassured.filter.session.SessionFilter;
import org.junit.jupiter.api.Test;

/** The logout button in the admin page must actually end the session. */
@QuarkusTest
class LogoutTest {

    private static final FormAuthConfig FORM = new FormAuthConfig("/j_security_check", "j_username", "j_password");

    @Test
    void loggingOutSendsTheNextRequestBackToTheLoginPage() {
        SessionFilter session = new SessionFilter();

        given().filter(session).auth().form("admin", "test-admin-password", FORM)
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
