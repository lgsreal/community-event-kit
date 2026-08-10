package com.communityeventkit.core.certificate;

import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.pdf.CertificateDocument;
import com.communityeventkit.core.storage.Storage;
import com.communityeventkit.core.theme.Theme;
import com.communityeventkit.core.theme.ThemeLoader;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;

/**
 * Decides whether an attendee may download a certificate and renders it.
 * Two gates, exactly as the portal is configured: the e-mail must be in the
 * uploaded CSV, or the attendee knows the event keyword.
 */
@ApplicationScoped
public class CertificateIssuer {

    private static final int MAX_NAME_LENGTH = 120;

    private final Storage storage;
    private final CertificateDocument document;
    private final ThemeLoader themes;

    public CertificateIssuer(Storage storage, CertificateDocument document, ThemeLoader themes) {
        this.storage = storage;
        this.document = document;
        this.themes = themes;
    }

    public Optional<CertificateConfig> config() {
        return storage.getConfig();
    }

    public Issued issue(CertificateRequest request) {
        Optional<CertificateConfig> configuration = storage.getConfig();
        if (configuration.isEmpty()) {
            return Issued.rejected("portal.noEvent");
        }
        CertificateConfig config = configuration.get();
        Messages messages = Messages.of(request.locale());

        if (config.requireCsvCheck()) {
            return storage.findAttendeeByEmail(request.email())
                    .map(attendee -> render(attendee.name(), config, messages))
                    .orElseGet(() -> Issued.rejected("portal.emailNotFound"));
        }
        if (isBlank(request.name())) {
            return Issued.rejected("portal.nameRequired");
        }
        if (!isPrintableName(request.name())) {
            return Issued.rejected("portal.nameInvalid");
        }
        if (!config.matchesKeyword(request.keyword())) {
            return Issued.rejected("portal.invalidKeyword");
        }
        return render(request.name().trim(), config, messages);
    }

    /** Renders for a known attendee, used by the admin bulk-email path. */
    public byte[] render(String attendeeName, CertificateConfig config, String locale) {
        return render(attendeeName, config, Messages.of(locale)).pdf();
    }

    private Issued render(String attendeeName, CertificateConfig config, Messages messages) {
        Theme theme = themes.load(null);
        return Issued.accepted(attendeeName, document.render(attendeeName, config, messages, theme));
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /** Whatever a visitor types ends up printed on the PDF, so keep it sane. */
    private static boolean isPrintableName(String name) {
        String trimmed = name.trim();
        return trimmed.length() <= MAX_NAME_LENGTH && trimmed.chars().noneMatch(Character::isISOControl);
    }

    /** Either a PDF or the message key explaining the refusal. */
    public record Issued(String attendeeName, byte[] pdf, String errorKey) {

        static Issued accepted(String attendeeName, byte[] pdf) {
            return new Issued(attendeeName, pdf, null);
        }

        static Issued rejected(String errorKey) {
            return new Issued(null, null, errorKey);
        }

        public boolean isAccepted() {
            return errorKey == null;
        }
    }
}
