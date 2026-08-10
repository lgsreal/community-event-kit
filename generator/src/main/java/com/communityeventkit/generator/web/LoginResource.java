package com.communityeventkit.generator.web;

import com.communityeventkit.core.i18n.Messages;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

/** Public login page for the form-based admin authentication. */
@Path("/")
@PermitAll
public class LoginResource {

    @CheckedTemplate(basePath = "")
    static class Templates {
        static native TemplateInstance login(Messages msg, boolean error);
    }

    @GET
    @Path("login")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance login(@QueryParam("error") boolean error) {
        return Templates.login(Messages.of(Messages.DEFAULT), error);
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance index() {
        return login(false);
    }
}
