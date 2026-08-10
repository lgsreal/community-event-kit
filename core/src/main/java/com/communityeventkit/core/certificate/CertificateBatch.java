package com.communityeventkit.core.certificate;

import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.storage.Storage;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;

/**
 * Renders and delivers a certificate to every attendee in the uploaded list.
 * The locale given here drives the PDF and the message bundle used for the
 * delivery, so both always agree.
 */
@ApplicationScoped
public class CertificateBatch {

    private final Storage storage;
    private final CertificateIssuer issuer;

    public CertificateBatch(Storage storage, CertificateIssuer issuer) {
        this.storage = storage;
        this.issuer = issuer;
    }

    public Result sendAll(String locale, CertificateDelivery delivery) {
        Optional<CertificateConfig> config = storage.getConfig();
        if (config.isEmpty()) {
            return Result.refused("admin.noConfig");
        }
        if (!delivery.isAvailable()) {
            return Result.refused("admin.smtpNotConfigured");
        }
        Messages messages = Messages.of(locale);
        List<Attendee> attendees = storage.getAttendees();
        int sent = 0;
        for (Attendee attendee : attendees) {
            byte[] pdf = issuer.render(attendee.name(), config.get(), locale);
            if (delivery.deliver(attendee, config.get(), pdf, messages)) {
                sent++;
            }
        }
        return new Result(sent, attendees.size(), null);
    }

    /** How many certificates went out, or the bundle key explaining the refusal. */
    public record Result(int sent, int total, String refusalKey) {

        static Result refused(String refusalKey) {
            return new Result(0, 0, refusalKey);
        }

        public int failed() {
            return total - sent;
        }

        public boolean isRefused() {
            return refusalKey != null;
        }
    }
}
