package com.communityeventkit.generator.cli;

import io.quarkus.picocli.runtime.PicocliCommandLineFactory;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import picocli.CommandLine;

/**
 * A failing command reports the problem, not a stack trace: the CLI is used by
 * organisers editing {@code event.yml}, not by developers debugging Java.
 */
@ApplicationScoped
public class CliConfiguration {

    @Produces
    CommandLine commandLine(PicocliCommandLineFactory factory) {
        return factory.create().setExecutionExceptionHandler((exception, commandLine, parseResult) -> {
            commandLine.getErr().println(commandLine.getColorScheme().errorText(message(exception)));
            return CommandLine.ExitCode.SOFTWARE;
        });
    }

    private static String message(Exception exception) {
        String message = exception.getMessage();
        return message == null || message.isBlank()
                ? exception.getClass().getSimpleName()
                : message;
    }
}
