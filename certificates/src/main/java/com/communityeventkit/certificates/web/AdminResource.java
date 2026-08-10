package com.communityeventkit.certificates.web;

import com.communityeventkit.certificates.mail.CertificateMailer;
import com.communityeventkit.core.certificate.Attendee;
import com.communityeventkit.core.certificate.CertificateBatch;
import com.communityeventkit.core.certificate.CertificateConfig;
import com.communityeventkit.core.certificate.ConfigForm;
import com.communityeventkit.core.certificate.ConfigFormInput;
import com.communityeventkit.core.certificate.ContentType;
import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.i18n.Notice;
import com.communityeventkit.core.security.User;
import com.communityeventkit.core.storage.Storage;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

/** Configures the event, uploads the attendee list and mails the certificates. */
@Path("/admin")
@RolesAllowed(User.ADMIN)
public class AdminResource {

    @CheckedTemplate(basePath = "admin")
    static class Templates {
        static native TemplateInstance index(AdminPage page);
    }

    private final Storage storage;
    private final CertificateBatch batch;
    private final CertificateMailer mailer;

    public AdminResource(Storage storage, CertificateBatch batch, CertificateMailer mailer) {
        this.storage = storage;
        this.batch = batch;
        this.mailer = mailer;
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance index() {
        return Templates.index(page(Messages.DEFAULT.toLanguageTag(), null));
    }

    @POST
    @Path("config")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance saveConfig(@RestForm String title,
            @RestForm String date,
            @RestForm String durationHours,
            @RestForm String eventUrl,
            @RestForm String signerName,
            @RestForm String signerRole,
            @RestForm String eventKeyword,
            @RestForm String requireCsvCheck,
            @RestForm("contentType") List<String> contentTypes,
            @RestForm("contentTitle") List<String> contentTitles,
            @RestForm("communityLogo") FileUpload communityLogo,
            @RestForm("sponsorLogo") FileUpload sponsorLogo,
            @RestForm("signature") FileUpload signature,
            @RestForm String locale) {
        CertificateConfig previous = storage.getConfig().orElse(null);
        CertificateConfig config;
        try {
            config = new CertificateConfig(
                    title,
                    ConfigFormInput.date(date),
                    ConfigFormInput.hours(durationHours),
                    eventUrl,
                    stored(communityLogo, previous == null ? null : previous.communityLogoPath()),
                    stored(sponsorLogo, previous == null ? null : previous.sponsorLogoPath()),
                    signerName,
                    signerRole,
                    stored(signature, previous == null ? null : previous.signaturePath()),
                    ConfigFormInput.contents(contentTypes, contentTitles),
                    requireCsvCheck != null,
                    eventKeyword);
        } catch (ConfigFormInput.InvalidInput e) {
            return Templates.index(page(locale, Notice.error(Messages.of(locale).get(e.messageKey()))));
        }
        storage.saveConfig(config);
        return Templates.index(page(locale, Notice.ok(Messages.of(locale).get("admin.saved"))));
    }

    @POST
    @Path("attendees")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance uploadAttendees(@RestForm("csv") FileUpload csv, @RestForm String locale) {
        Messages messages = Messages.of(locale);
        try {
            int imported = storage.saveAttendeesCsv(read(csv));
            return Templates.index(page(locale, Notice.ok(messages.format("admin.csvImported", imported))));
        } catch (IllegalArgumentException e) {
            return Templates.index(page(locale, Notice.error(messages.get("admin.csvInvalid"))));
        }
    }

    /**
     * Sends every attendee their certificate. The PDF and the e-mail body both
     * follow the locale picked here.
     */
    @POST
    @Path("send")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance sendAll(@RestForm String locale) {
        Messages messages = Messages.of(locale);
        CertificateBatch.Result result = batch.sendAll(locale, mailer);
        Notice message = result.isRefused()
                ? Notice.error(messages.get(result.refusalKey()))
                : Notice.ok(messages.format("admin.sendResult", result.sent(), result.total(), result.failed()));
        return Templates.index(page(locale, message));
    }

    private AdminPage page(String locale, Notice message) {
        Messages messages = Messages.of(locale);
        return new AdminPage(
                messages,
                locale == null ? messages.tag() : locale,
                ConfigForm.of(storage.getConfig().orElse(null)),
                storage.getAttendees(),
                List.of(ContentType.values()),
                mailer.isConfigured(),
                message);
    }

    private String stored(FileUpload upload, String previous) {
        if (upload == null || upload.fileName() == null || upload.fileName().isBlank()) {
            return previous;
        }
        return storage.saveUploadedFile(readBytes(upload), upload.fileName());
    }

    private static String read(FileUpload upload) {
        return new String(readBytes(upload), StandardCharsets.UTF_8);
    }

    private static byte[] readBytes(FileUpload upload) {
        try {
            return Files.readAllBytes(upload.uploadedFile());
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read upload " + upload.fileName(), e);
        }
    }

    /** View model of the admin page. */
    public record AdminPage(
            Messages msg,
            String locale,
            ConfigForm form,
            List<Attendee> attendees,
            List<ContentType> contentTypes,
            boolean smtpConfigured,
            Notice message) {
    }
}
