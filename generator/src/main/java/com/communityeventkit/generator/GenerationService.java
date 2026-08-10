package com.communityeventkit.generator;

import com.communityeventkit.core.ai.AiProvider;
import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.model.Event;
import com.communityeventkit.core.model.EventParser;
import com.communityeventkit.core.theme.Theme;
import com.communityeventkit.core.theme.ThemeLoader;
import com.communityeventkit.generator.ai.AiProviders;
import com.communityeventkit.generator.output.OutputGenerator;
import io.quarkus.arc.All;
import jakarta.enterprise.context.ApplicationScoped;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * The one place generation happens. The CLI and the admin UI are thin adapters
 * over this service, which is what keeps them at feature parity.
 */
@ApplicationScoped
public class GenerationService {

    private final EventParser parser;
    private final ThemeLoader themes;
    private final AiProviders providers;
    private final List<OutputGenerator> generators;

    public GenerationService(
            EventParser parser,
            ThemeLoader themes,
            AiProviders providers,
            @All List<OutputGenerator> generators) {
        this.parser = parser;
        this.themes = themes;
        this.providers = providers;
        this.generators = generators;
    }

    public List<OutputGenerator> availableGenerators() {
        return generators.stream()
                .sorted(java.util.Comparator.comparing(OutputGenerator::id))
                .toList();
    }

    public GenerationResult generate(GenerationRequest request) {
        Event event = parser.parse(request.eventFile());
        Theme theme = themes.load(request.theme() == null ? event.themeName() : request.theme());
        AiProvider ai = providers.byId(request.provider());
        Locale locale = Messages.toLocale(request.locale());

        List<String> written = new ArrayList<>();
        for (OutputGenerator generator : selected(request)) {
            generator.generate(event, theme, ai, locale, request.outputDir());
            written.add(generator.fileName());
        }
        written.sort(String::compareTo);
        return new GenerationResult(request.outputDir(), written);
    }

    /** Generates a single output and returns the file, for direct download. */
    public Optional<Path> generateOne(GenerationRequest request, String generatorId) {
        Optional<OutputGenerator> generator = generators.stream()
                .filter(candidate -> candidate.id().equals(generatorId))
                .findFirst();
        if (generator.isEmpty()) {
            return Optional.empty();
        }
        Event event = parser.parse(request.eventFile());
        Theme theme = themes.load(request.theme() == null ? event.themeName() : request.theme());
        generator.get().generate(event, theme, providers.byId(request.provider()),
                Messages.toLocale(request.locale()), request.outputDir());
        Path file = request.outputDir().resolve(generator.get().fileName());
        return Files.isRegularFile(file) ? Optional.of(file) : Optional.empty();
    }

    public java.util.List<String> availableThemes() {
        return themes.names();
    }

    public Path createTemporaryOutputDir() {
        try {
            return Files.createTempDirectory("cek-output");
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot create output directory", e);
        }
    }

    private List<OutputGenerator> selected(GenerationRequest request) {
        return generators.stream()
                .filter(generator -> request.includesEverythingDefault()
                        ? generator.enabledByDefault()
                        : request.outputs().contains(generator.id()))
                .sorted(java.util.Comparator.comparing(OutputGenerator::id))
                .toList();
    }
}
