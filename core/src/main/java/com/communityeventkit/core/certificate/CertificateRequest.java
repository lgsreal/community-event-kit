package com.communityeventkit.core.certificate;

/**
 * What an attendee typed on the public page. Which fields matter depends on
 * {@link CertificateConfig#requireCsvCheck()}.
 */
public record CertificateRequest(String email, String name, String keyword, String locale) {
}
