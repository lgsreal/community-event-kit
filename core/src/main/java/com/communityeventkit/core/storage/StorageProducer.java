package com.communityeventkit.core.storage;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import java.nio.file.Path;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/** Exposes the file-based storage rooted at {@code cek.data-dir}. */
public class StorageProducer {

    @ConfigProperty(name = "cek.data-dir", defaultValue = "data")
    String dataDir;

    @Produces
    @ApplicationScoped
    public Storage storage() {
        return new FileStorage(Path.of(dataDir));
    }
}
