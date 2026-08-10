package com.communityeventkit.generator.web;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

/** The admin form, mirroring the CLI options one for one. */
public class GenerateForm {

    @RestForm("event")
    public FileUpload eventFile;

    @RestForm
    public String theme;

    @RestForm
    public String locale = "pt-BR";

    @RestForm
    public String provider = "none";

    @RestForm("group")
    public List<String> groups;

    public Set<String> groups() {
        return groups == null ? Set.of() : new LinkedHashSet<>(groups);
    }
}
