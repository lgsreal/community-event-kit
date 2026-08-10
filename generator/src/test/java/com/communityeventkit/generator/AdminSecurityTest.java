package com.communityeventkit.generator;

import static io.restassured.RestAssured.given;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

/** The admin UI must never be reachable without logging in. */
@QuarkusTest
class AdminSecurityTest {

    @Test
    void adminRoutesRedirectToLogin() {
        given().redirects().follow(false)
                .when().get("/admin")
                .then().statusCode(302).header("location", org.hamcrest.Matchers.containsString("/login"));
    }

    @Test
    void generationRoutesAreProtected() {
        given().redirects().follow(false)
                .multiPart("locale", "pt-BR")
                .when().post("/admin/generate/qr-code")
                .then().statusCode(302);
    }

    @Test
    void loginPageIsPublic() {
        given().when().get("/login").then().statusCode(200);
    }

    @Test
    void wrongPasswordIsRejected() {
        given().redirects().follow(false)
                .formParam("j_username", "admin")
                .formParam("j_password", "wrong")
                .when().post("/j_security_check")
                .then().statusCode(302)
                .header("location", org.hamcrest.Matchers.containsString("error"));
    }
}
