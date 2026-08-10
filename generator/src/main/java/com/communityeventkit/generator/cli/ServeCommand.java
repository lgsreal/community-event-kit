package com.communityeventkit.generator.cli;

import io.quarkus.runtime.Quarkus;
import picocli.CommandLine.Command;

/**
 * Runs the admin web UI instead of generating and exiting. Every other command
 * is one-shot, so this is the only one that keeps the HTTP server alive.
 */
@Command(name = "serve", mixinStandardHelpOptions = true,
        description = "Serve the admin web UI until interrupted")
public class ServeCommand implements Runnable {

    @Override
    public void run() {
        Quarkus.waitForExit();
    }
}
