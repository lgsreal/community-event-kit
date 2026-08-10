package com.communityeventkit.certificates.web;

import com.communityeventkit.certificates.mail.CertificateMailer;
import com.communityeventkit.core.certificate.Attendee;
import com.communityeventkit.core.certificate.CertificateConfig;
import com.communityeventkit.core.certificate.CertificateIssuer;
import com.communityeventkit.core.certificate.ContentType;
import com.communityeventkit.core.certificate.EventContent;
import com.communityeventkit.core.i18n.Messages;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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
    private final CertificateIssuer issuer;
    private final CertificateMailer mailer;

    public AdminResource(Storage storage, CertificateIssuer issuer, CertificateMailer mailer) {
        this.storage = storage;
        this.issuer = issuer;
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
        CertificateConfig config = new CertificateConfig(
                title,
                date == null || date.isBlank() ? null : LocalDate.parse(date),
                parseHours(durationHours),
                eventUrl,
                stored(communityLogo, previous == null ? null : previous.communityLogoPath()),
                stored(sponsorLogo, previous == null ? null : previous.sponsorLogoPath()),
                signerName,
                signerRole,
                stored(signature, previous == null ? null : previous.signaturePath()),
                contents(contentTypes, contentTitles),
                requireCsvCheck != null,
                eventKeyword);
        storage.saveConfig(config);
        return Templates.index(page(locale, Messages.of(locale).get("admin.saved")));
    }

    @POST
    @Path("attendees")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance uploadAttendees(@RestForm("csv") FileUpload csv, @RestForm String locale) {
        int imported = storage.saveAttendeesCsv(read(csv));
        return Templates.index(page(locale, Messages.of(locale).format("admin.csvImported", imported)));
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
        Optional<CertificateConfig> config = storage.getConfig();
        if (config.isEmpty()) {
            return Templates.index(page(locale, messages.get("admin.noConfig")));
        }
        if (!mailer.isConfigured()) {
            return Templates.index(page(locale, messages.get("admin.smtpNotConfigured")));
        }
        List<Attendee> attendees = storage.getAttendees();
        int sent = 0;
        for (Attendee attendee : attendees) {
            byte[] pdf = issuer.render(attendee.name(), config.get(), locale);
            if (mailer.send(attendee, config.get(), pdf, messages)) {
                sent++;
            }
        }
        return Templates.index(page(locale,
                messages.format("admin.sendResult", sent, attendees.size(), attendees.size() - sent)));
    }

    private AdminPage page(String locale, String message) {
        Messages messages = Messages.of(locale);
        return new AdminPage(
                messages,
                locale == null ? messages.tag() : locale,
                storage.getConfig().orElse(null),
                contentSlots(storage.getConfig().orElse(null)),
                storage.getAttendees(),
                List.of(ContentType.values()),
                mailer.isConfigured(),
                message);
    }

    /** Five editable content rows, pre-filled with whatever is configured. */
    private static List<EventContent> contentSlots(CertificateConfig config) {
        List<EventContent> existing = config == null ? List.of() : config.validContents();
        List<EventContent> slots = new ArrayList<>(existing);
        while (slots.size() < 5) {
            slots.add(new EventContent(ContentType.PALESTRA, ""));
        }
        return slots;
    }

    private String stored(FileUpload upload, String previous) {
        if (upload == null || upload.fileName() == null || upload.fileName().isBlank()) {
            return previous;
        }
        return storage.saveUploadedFile(readBytes(upload), upload.fileName());
    }

    private static List<EventContent> contents(List<String> types, List<String> titles) {
        List<EventContent> contents = new ArrayList<>();
        if (types == null || titles == null) {
            return contents;
        }
        for (int i = 0; i < titles.size(); i++) {
            String title = titles.get(i);
            if (title != null && !title.isBlank()) {
                contents.add(new EventContent(ContentType.from(i < types.size() ? types.get(i) : null), title.trim()));
            }
        }
        return contents;
    }

    private static double parseHours(String value) {
        try {
            return value == null || value.isBlank() ? 0 : Double.parseDouble(value.replace(',', '.'));
        } catch (NumberFormatException e) {
            return 0;
        }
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
            CertificateConfig config,
            List<EventContent> contentSlots,
            List<Attendee> attendees,
            List<ContentType> contentTypes,
            boolean smtpConfigured,
            String message) {
    }
}
