package com.communityeventkit.generator;

import io.restassured.authentication.FormAuthConfig;

/** Form login used by the admin tests. */
final class TestAuth {

    static final FormAuthConfig FORM = new FormAuthConfig("/j_security_check", "j_username", "j_password");

    private TestAuth() {
    }
}
