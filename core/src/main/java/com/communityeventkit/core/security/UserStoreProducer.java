package com.communityeventkit.core.security;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.Produces;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

/**
 * Publishes the user store and seeds the first administrator from
 * {@code CEK_ADMIN_USERNAME} / {@code CEK_ADMIN_PASSWORD} when it is empty.
 */
public class UserStoreProducer {

    private static final Logger LOG = Logger.getLogger(UserStoreProducer.class);

    /** Passwords that public examples use; refused so no instance ships with them. */
    private static final Set<String> PLACEHOLDERS =
            Set.of("change-me", "changeme", "password", "admin", "secret");

    private static final int MIN_PASSWORD_LENGTH = 12;

    @ConfigProperty(name = "cek.data-dir", defaultValue = "data")
    String dataDir;

    @ConfigProperty(name = "cek.admin.username")
    Optional<String> adminUsername;

    @ConfigProperty(name = "cek.admin.password")
    Optional<String> adminPassword;

    @Produces
    @ApplicationScoped
    public UserStore userStore() {
        return new UserStore(Path.of(dataDir));
    }

    private static boolean isWeak(String password) {
        return password.length() < MIN_PASSWORD_LENGTH
                || PLACEHOLDERS.contains(password.toLowerCase(Locale.ROOT));
    }

    void bootstrap(@Observes StartupEvent event, UserStore users) {
        if (!users.isEmpty()) {
            return;
        }
        if (adminUsername.isEmpty() || adminPassword.isEmpty()) {
            LOG.debug("No users configured; admin login stays disabled until"
                    + " CEK_ADMIN_USERNAME and CEK_ADMIN_PASSWORD are set.");
            return;
        }
        String password = adminPassword.get();
        if (isWeak(password)) {
            LOG.errorf("Refusing to seed administrator '%s': CEK_ADMIN_PASSWORD must be at least %d characters"
                    + " and must not be an example value. No user was created.",
                    adminUsername.get(), MIN_PASSWORD_LENGTH);
            return;
        }
        users.add(adminUsername.get(), password, User.ADMIN);
        LOG.infof("Seeded administrator '%s'", adminUsername.get());
    }
}
