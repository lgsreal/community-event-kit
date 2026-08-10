package com.communityeventkit.generator.cli;

import com.communityeventkit.core.security.UserStore;
import io.quarkus.runtime.Quarkus;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import picocli.CommandLine.Command;

/**
 * Runs the admin web UI instead of generating and exiting. Every other command
 * is one-shot, so this is the only one that keeps the HTTP server alive.
 */
@Command(name = "serve", mixinStandardHelpOptions = true,
        description = "Serve the admin web UI until interrupted")
public class ServeCommand implements Runnable {

    private final UserStore users;
    private final int port;

    public ServeCommand(
            UserStore users,
            @ConfigProperty(name = "quarkus.http.port", defaultValue = "8080") int port) {
        this.users = users;
        this.port = port;
    }

    @Override
    public void run() {
        if (users.isEmpty()) {
            System.out.println("No users configured: set CEK_ADMIN_USERNAME and CEK_ADMIN_PASSWORD"
                    + " and restart to enable admin login.");
        }
        System.out.println("Admin UI on http://localhost:" + port + "/admin (Ctrl+C to stop)");
        Quarkus.waitForExit();
    }
}
