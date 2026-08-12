package com.communityeventkit.certificates.web;

import com.communityeventkit.core.certificate.CertificateConfig;
import com.communityeventkit.core.certificate.CertificateIssuer;
import com.communityeventkit.core.certificate.CertificateRequest;
import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.qr.QrCodes;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import io.vertx.core.http.HttpServerRequest;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.Optional;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.resteasy.reactive.RestForm;

/** The page attendees use to download their own certificate. No login. */
@Path("/")
@PermitAll
public class PortalResource {

    @CheckedTemplate(basePath = "")
    static class Templates {
        static native TemplateInstance portal(PortalPage page);
    }

    private static final String GENERIC_ERROR_KEY = "portal.invalidRequest";

    private final CertificateIssuer issuer;
    private final DownloadRateLimiter rateLimiter;
    private final String publicUrl;

    public PortalResource(CertificateIssuer issuer,
            DownloadRateLimiter rateLimiter,
            @ConfigProperty(name = "cek.public-url", defaultValue = "http://localhost:8081/") String publicUrl) {
        this.issuer = issuer;
        this.rateLimiter = rateLimiter;
        this.publicUrl = publicUrl;
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance index(@QueryParam("lang") String lang) {
        return Templates.portal(page(lang, null));
    }

    @POST
    @Path("certificate")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces({ "application/pdf", MediaType.TEXT_HTML })
    public Response download(
            @Context HttpServerRequest request,
            @RestForm String email,
            @RestForm String name,
            @RestForm String keyword,
            @RestForm String lang) {
        String clientIp = request.remoteAddress() == null ? "unknown" : request.remoteAddress().host();
        if (!rateLimiter.allow(clientIp)) {
            return Response.status(Response.Status.TOO_MANY_REQUESTS)
                    .type(MediaType.TEXT_HTML)
                    .entity(Templates.portal(page(lang, Messages.of(lang).get(GENERIC_ERROR_KEY))).render())
                    .build();
        }
        Messages messages = Messages.of(lang);
        CertificateIssuer.Issued issued = issuer.issue(new CertificateRequest(email, name, keyword, lang));
        if (!issued.isAccepted()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .type(MediaType.TEXT_HTML)
                    .entity(Templates.portal(page(lang, messages.get(GENERIC_ERROR_KEY))).render())
                    .build();
        }
        String fileName = messages.get("portal.fileName") + "-" + slug(issued.attendeeName()) + ".pdf";
        return Response.ok(issued.pdf(), "application/pdf")
                .header("Content-Disposition", "attachment; filename=\"" + fileName + "\"")
                .build();
    }

    private PortalPage page(String lang, String error) {
        Messages messages = Messages.of(lang);
        Optional<CertificateConfig> config = issuer.config();
        return new PortalPage(
                messages,
                messages.tag(),
                config.orElse(null),
                config.map(c -> messages.date(c.date())).orElse(""),
                QrCodes.dataUri(publicUrl, 220),
                error);
    }

    private static String slug(String value) {
        return value.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }

    /** View model of the public page. */
    public record PortalPage(
            Messages msg,
            String lang,
            CertificateConfig config,
            String eventDate,
            String qr,
            String error) {
    }
}
