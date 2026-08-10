package com.communityeventkit.generator.cli;

import com.communityeventkit.generator.GenerationRequest;
import com.communityeventkit.generator.GenerationResult;
import com.communityeventkit.generator.GenerationService;
import com.communityeventkit.generator.OutputSelection;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

/** {@code community-event generate events/aug26.yml} */
@Command(name = "generate", mixinStandardHelpOptions = true,
        description = "Generate communication assets from an event.yml")
public class GenerateCommand implements Runnable {

    private final GenerationService generation;

    public GenerateCommand(GenerationService generation) {
        this.generation = generation;
    }

    @Parameters(index = "0", paramLabel = "<event.yml>", description = "Event definition file")
    Path eventFile;

    @Option(names = "--youtube", description = "YouTube banner only")
    boolean youtube;

    @Option(names = "--social", description = "Social banners and posts only")
    boolean social;

    @Option(names = "--email", description = "Confirmation email only")
    boolean email;

    @Option(names = "--website", description = "Event website only")
    boolean website;

    @Option(names = "--agenda", description = "Agenda PDF only")
    boolean agenda;

    @Option(names = "--qr", description = "Registration QR code only")
    boolean qr;

    @Option(names = "--provider", defaultValue = "none", description = "openai | gemini | anthropic | none")
    String provider;

    @Option(names = "--theme", description = "Theme name (defaults to the one in event.yml)")
    String theme;

    @Option(names = "--locale", defaultValue = "pt-BR", description = "pt-BR | en")
    String locale;

    @Option(names = { "-o", "--output" }, defaultValue = "output", description = "Output directory")
    Path outputDir;

    @Override
    public void run() {
        GenerationResult result = generation.generate(new GenerationRequest(
                eventFile, OutputSelection.expand(groups()), theme, locale, provider, outputDir));

        System.out.println("Generated " + result.files().size() + " file(s) in " + result.outputDir());
        result.files().forEach(file -> System.out.println("  - " + file));
    }

    private Set<String> groups() {
        Set<String> groups = new LinkedHashSet<>();
        if (youtube) {
            groups.add("youtube");
        }
        if (social) {
            groups.add("social");
        }
        if (email) {
            groups.add("email");
        }
        if (website) {
            groups.add("website");
        }
        if (agenda) {
            groups.add("agenda");
        }
        if (qr) {
            groups.add("qr");
        }
        return groups;
    }
}
