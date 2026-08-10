package com.communityeventkit.certificates.web;

import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.Date;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Ends the session. Form authentication keeps the identity in a cookie, so
 * expiring that cookie is all there is to a logout.
 */
@Path("/logout")
@PermitAll
public class LogoutResource {

    private final String cookieName;

    public LogoutResource(
            @ConfigProperty(name = "quarkus.http.auth.form.cookie-name",
                    defaultValue = "quarkus-credential") String cookieName) {
        this.cookieName = cookieName;
    }

    @POST
    public Response logout() {
        NewCookie expired = new NewCookie.Builder(cookieName)
                .value("")
                .path("/")
                .maxAge(0)
                .expiry(new Date(0))
                .httpOnly(true)
                .build();
        return Response.seeOther(URI.create("/login")).cookie(expired).build();
    }
}
