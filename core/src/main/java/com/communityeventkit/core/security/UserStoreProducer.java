package com.communityeventkit.core.security;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.Produces;
import java.nio.file.Path;
import java.util.Optional;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

/**
 * Publishes the user store and seeds the first administrator from
 * {@code CEK_ADMIN_USERNAME} / {@code CEK_ADMIN_PASSWORD} when it is empty.
 */
public class UserStoreProducer {

    private static final Logger LOG = Logger.getLogger(UserStoreProducer.class);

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

    void bootstrap(@Observes StartupEvent event, UserStore users) {
        if (!users.isEmpty()) {
            return;
        }
        if (adminUsername.isEmpty() || adminPassword.isEmpty()) {
            LOG.warn("No users configured. Set CEK_ADMIN_USERNAME and CEK_ADMIN_PASSWORD to enable admin login.");
            return;
        }
        users.add(adminUsername.get(), adminPassword.get(), User.ADMIN);
        LOG.infof("Seeded administrator '%s'", adminUsername.get());
    }
}
