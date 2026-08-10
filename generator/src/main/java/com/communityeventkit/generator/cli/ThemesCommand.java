package com.communityeventkit.generator.cli;

import com.communityeventkit.generator.GenerationService;
import picocli.CommandLine.Command;

/** Lists what this build can produce, so the CLI is self-describing. */
@Command(name = "outputs", description = "List available output generators")
public class ThemesCommand implements Runnable {

    private final GenerationService generation;

    public ThemesCommand(GenerationService generation) {
        this.generation = generation;
    }

    @Override
    public void run() {
        generation.availableGenerators().forEach(generator ->
                System.out.println(generator.id() + " -> " + generator.fileName()));
    }
}
