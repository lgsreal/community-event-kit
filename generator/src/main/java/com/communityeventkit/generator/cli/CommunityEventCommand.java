package com.communityeventkit.generator.cli;

import io.quarkus.picocli.runtime.annotations.TopCommand;
import picocli.CommandLine.Command;

/** Entry point of the {@code community-event} CLI. */
@TopCommand
@Command(name = "community-event", mixinStandardHelpOptions = true,
        subcommands = { GenerateCommand.class, ThemesCommand.class, ServeCommand.class },
        description = "Events as Code: generate event assets from event.yml")
public class CommunityEventCommand {
}
