package com.communityeventkit.core.certificate;

import com.communityeventkit.core.i18n.Messages;

/** How a rendered certificate reaches an attendee; e-mail today, more later. */
public interface CertificateDelivery {

    /** Whether delivery is usable at all, e.g. whether SMTP is configured. */
    boolean isAvailable();

    /** Returns false when this single attendee could not be reached. */
    boolean deliver(Attendee attendee, CertificateConfig config, byte[] pdf, Messages messages);
}
