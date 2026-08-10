package com.communityeventkit.core.storage;

import com.communityeventkit.core.certificate.Attendee;
import com.communityeventkit.core.certificate.CertificateConfig;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * Persistence seam. The bundled implementation is file based; a database one
 * can be dropped in without touching callers.
 */
public interface Storage {

    Optional<CertificateConfig> getConfig();

    void saveConfig(CertificateConfig config);

    List<Attendee> getAttendees();

    Optional<Attendee> findAttendeeByEmail(String email);

    /** Stores the raw CSV and returns the number of valid attendees found. */
    int saveAttendeesCsv(String csv);

    /** Stores an upload and returns its storage-relative path. */
    String saveUploadedFile(byte[] content, String fileName);

    Optional<byte[]> readUploadedFile(String relativePath);

    Path resolve(String relativePath);
}
