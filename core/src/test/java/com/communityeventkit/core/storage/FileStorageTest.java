package com.communityeventkit.core.storage;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.communityeventkit.core.certificate.CertificateConfig;
import com.communityeventkit.core.certificate.ContentType;
import com.communityeventkit.core.certificate.EventContent;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileStorageTest {

    @TempDir
    Path dataDir;

    @Test
    void savesAndReloadsConfig() {
        Storage storage = new FileStorage(dataDir);
        CertificateConfig config = new CertificateConfig("Meetup", LocalDate.of(2026, 8, 26), 3.5,
                "https://example.org", null, null, "Ada", "Organizer", null,
                List.of(new EventContent(ContentType.PALESTRA, "Serverless")), true, "cloud");

        storage.saveConfig(config);

        CertificateConfig reloaded = storage.getConfig().orElseThrow();
        assertEquals(config.title(), reloaded.title());
        assertEquals(config.date(), reloaded.date());
        assertEquals(3.5, reloaded.durationHours());
        assertTrue(reloaded.requireCsvCheck());
        assertEquals("Serverless", reloaded.validContents().get(0).title());
    }

    @Test
    void importsAttendeesFromCsvAndFindsThemByEmailIgnoringCase() {
        Storage storage = new FileStorage(dataDir);

        int imported = storage.saveAttendeesCsv("name,email\nAda Lovelace,ada@example.org\nGrace,grace@example.org\n");

        assertEquals(2, imported);
        assertEquals(2, storage.getAttendees().size());
        assertEquals("Ada Lovelace", storage.findAttendeeByEmail("ADA@example.org").orElseThrow().name());
        assertTrue(storage.findAttendeeByEmail("nobody@example.org").isEmpty());
    }

    @Test
    void storesAndReadsUploads() {
        Storage storage = new FileStorage(dataDir);
        byte[] content = "logo".getBytes();

        String relative = storage.saveUploadedFile(content, "logo.png");

        assertArrayEquals(content, storage.readUploadedFile(relative).orElseThrow());
        assertTrue(storage.resolve(relative).toFile().isFile());
    }
}
