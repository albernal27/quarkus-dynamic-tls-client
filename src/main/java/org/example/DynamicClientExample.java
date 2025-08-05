package org.example;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.RestClientBuilder;

import javax.net.ssl.SSLContext;
import java.net.URL;

@Path("/test-client")
public class DynamicClientExample {

    @Inject
    SslContextRegistry registry;

    @Inject
    SecretsManagerCertificateProvider certProvider;

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String testCall() throws Exception {
        String backendAlias = "epm";

        if (registry.getSslContext(backendAlias) == null) {
            var pemPath = certProvider.downloadCertToTempFile("cert-epm", "cert-epm.pem");
            SSLContext ctx = DynamicTrustManagerLoader.loadContextFromPem(pemPath);
            registry.register(backendAlias, ctx);
        }

        SSLContext ctx = registry.getSslContext(backendAlias);

        var client = RestClientBuilder.newBuilder()
            .baseUrl(new URL("https://example.com")) // reemplaza con la URL real
            .sslContext(ctx)
            .build(TestApiClient.class);

        return client.ping();
    }
}
