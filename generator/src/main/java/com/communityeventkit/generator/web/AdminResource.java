package com.communityeventkit.generator.web;

import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.i18n.Notice;
import com.communityeventkit.core.model.EventValidationException;
import com.communityeventkit.core.security.User;
import com.communityeventkit.core.storage.Storage;
import com.communityeventkit.generator.GenerationRequest;
import com.communityeventkit.generator.GenerationResult;
import com.communityeventkit.generator.GenerationService;
import com.communityeventkit.generator.OutputSelection;
import com.communityeventkit.generator.ai.AiProviders;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Set;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

/**
 * Admin UI: every CLI flag is available here, over the same
 * {@link GenerationService}.
 */
@Path("/admin")
@RolesAllowed(User.ADMIN)
public class AdminResource {

    private static final org.jboss.logging.Logger LOG = org.jboss.logging.Logger.getLogger(AdminResource.class);

    @CheckedTemplate(basePath = "admin")
    static class Templates {
        static native TemplateInstance index(GeneratorPage page);
    }

    private final GenerationService generation;
    private final AiProviders providers;
    private final Storage storage;
    private final java.nio.file.Path defaultEventFile;
    private final java.nio.file.Path defaultOutputDir;

    public AdminResource(
            GenerationService generation,
            AiProviders providers,
            Storage storage,
            @ConfigProperty(name = "cek.event-file", defaultValue = "events/aug26.yml") String eventFile,
            @ConfigProperty(name = "cek.output-dir", defaultValue = "output") String outputDir) {
        this.generation = generation;
        this.providers = providers;
        this.storage = storage;
        this.defaultEventFile = java.nio.file.Path.of(eventFile);
        this.defaultOutputDir = java.nio.file.Path.of(outputDir);
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance index() {
        return Templates.index(page(new GenerateForm(), List.of(), null));
    }

    @POST
    @jakarta.ws.rs.Path("/generate")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance generate(@BeanParam GenerateForm form) {
        try {
            GenerationResult result = generation.generate(request(form, defaultOutputDir));
            return Templates.index(page(form, result.files(), Notice.ok(
                    Messages.of(form.locale).format("generator.done", result.outputDir().toAbsolutePath()))));
        } catch (EventValidationException e) {
            return Templates.index(page(form, List.of(), Notice.error(e.getMessage())));
        }
    }

    /** Streams a single asset, byte-for-byte identical to the CLI output. */
    @POST
    @jakarta.ws.rs.Path("/generate/{id}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Response generateOne(@jakarta.ws.rs.PathParam("id") String id, @BeanParam GenerateForm form) {
        java.nio.file.Path outputDir = generation.createTemporaryOutputDir();
        try {
            return generation.generateOne(request(form, outputDir), id)
                    .map(file -> Response.ok(read(file))
                            .header("Content-Disposition", "attachment; filename=\"" + file.getFileName() + "\"")
                            .build())
                    .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
        } finally {
            deleteRecursively(outputDir);
        }
    }

    @POST
    @jakarta.ws.rs.Path("/assets")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance upload(@RestForm("asset") FileUpload asset, @RestForm String locale) {
        String stored = storage.saveUploadedFile(read(asset.uploadedFile()), asset.fileName());
        GenerateForm form = new GenerateForm();
        form.locale = locale;
        return Templates.index(page(form, List.of(), Notice.ok(stored)));
    }

    private GenerationRequest request(GenerateForm form, java.nio.file.Path outputDir) {
        java.nio.file.Path eventFile = uploaded(form).orElse(defaultEventFile);
        Set<String> outputs = OutputSelection.expand(form.groups());
        return new GenerationRequest(eventFile, outputs, form.theme, form.locale, form.provider, outputDir);
    }

    /** A form submitted with no file chosen carries an empty part, not null. */
    private static java.util.Optional<java.nio.file.Path> uploaded(GenerateForm form) {
        if (form.eventFile == null) {
            return java.util.Optional.empty();
        }
        java.nio.file.Path file = form.eventFile.uploadedFile();
        try {
            return file != null && Files.size(file) > 0 ? java.util.Optional.of(file) : java.util.Optional.empty();
        } catch (IOException e) {
            return java.util.Optional.empty();
        }
    }

    private GeneratorPage page(GenerateForm form, List<String> files, Notice message) {
        Messages messages = Messages.of(form.locale);
        return new GeneratorPage(
                messages,
                form.locale,
                OutputSelection.GROUPS.keySet().stream().sorted().toList(),
                form.groups(),
                generation.availableThemes(),
                form.theme,
                providers.ids(),
                form.provider,
                generation.availableGenerators().stream().map(g -> g.id()).toList(),
                files,
                message,
                defaultEventFile.toString());
    }

    private static void deleteRecursively(java.nio.file.Path directory) {
        try (var paths = Files.walk(directory)) {
            paths.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException e) {
                    LOG.debugf("Could not delete %s: %s", path, e.getMessage());
                }
            });
        } catch (IOException e) {
            LOG.debugf("Could not clean up %s: %s", directory, e.getMessage());
        }
    }

    private static byte[] read(java.nio.file.Path file) {
        try {
            return Files.readAllBytes(file);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + file, e);
        }
    }

    /** View model of the admin page. */
    public record GeneratorPage(
            Messages msg,
            String locale,
            List<String> groups,
            Set<String> selectedGroups,
            List<String> themes,
            String theme,
            List<String> providers,
            String provider,
            List<String> generators,
            List<String> files,
            Notice message,
            String eventFile) {
    }
}
