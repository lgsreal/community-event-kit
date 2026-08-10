package com.communityeventkit.core.security;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** An instance administrator. Passwords are stored bcrypt-hashed. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record User(String username, String passwordHash, String role) {

    public static final String ADMIN = "admin";
}
