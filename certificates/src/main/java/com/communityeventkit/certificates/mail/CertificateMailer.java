package com.communityeventkit.certificates.mail;

import com.communityeventkit.core.certificate.Attendee;
import com.communityeventkit.core.certificate.CertificateDelivery;
import com.communityeventkit.core.certificate.CertificateConfig;
import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.text.Html;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

/**
 * Mails a certificate. Subject, body and attachment name all follow the locale
 * chosen by the administrator.
 */
@ApplicationScoped
public class CertificateMailer implements CertificateDelivery {

    private static final Logger LOG = Logger.getLogger(CertificateMailer.class);

    private final Mailer mailer;
    private final Template body;
    private final boolean smtpConfigured;

    public CertificateMailer(
            Mailer mailer,
            @Location("mail/certificate.html") Template body,
            @ConfigProperty(name = "cek.smtp-configured", defaultValue = "false") boolean smtpConfigured) {
        this.mailer = mailer;
        this.body = body;
        this.smtpConfigured = smtpConfigured;
    }

    @Override
    public boolean isAvailable() {
        return smtpConfigured;
    }

    public boolean isConfigured() {
        return smtpConfigured;
    }

    @Override
    public boolean deliver(Attendee attendee, CertificateConfig config, byte[] pdf, Messages messages) {
        String html = body
                .data("msg", messages)
                .data("attendee", attendee)
                .data("config", config)
                .data("safeTitle", Html.escape(config.title()))
                .render();
        String fileName = messages.get("portal.fileName") + ".pdf";
        try {
            mailer.send(Mail.withHtml(attendee.email(), messages.format("email.subject", config.title()), html)
                    .addAttachment(fileName, pdf, "application/pdf"));
            return true;
        } catch (RuntimeException e) {
            LOG.warnf("Could not e-mail %s: %s", attendee.email(), e.getMessage());
            return false;
        }
    }
}
