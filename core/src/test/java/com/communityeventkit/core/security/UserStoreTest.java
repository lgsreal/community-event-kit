package com.communityeventkit.core.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class UserStoreTest {

    @TempDir
    Path dataDir;

    @Test
    void hashesPasswordsAndAuthenticates() {
        UserStore users = new UserStore(dataDir);

        User created = users.add("admin", "s3cret", User.ADMIN);

        assertNotEquals("s3cret", created.passwordHash());
        assertTrue(users.matches("admin", "s3cret"));
        assertTrue(users.matches("ADMIN", "s3cret"));
        assertFalse(users.matches("admin", "wrong"));
        assertFalse(users.matches("ghost", "s3cret"));
        assertEquals(1, users.all().size());
    }
}
