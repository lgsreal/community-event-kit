package com.communityeventkit.generator.cli;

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

    private final int port;

    public ServeCommand(@ConfigProperty(name = "quarkus.http.port", defaultValue = "8080") int port) {
        this.port = port;
    }

    @Override
    public void run() {
        System.out.println("Admin UI on http://localhost:" + port + "/admin (Ctrl+C to stop)");
        Quarkus.waitForExit();
    }
}
