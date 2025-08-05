package org.example;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.annotation.PostConstruct;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import javax.net.ssl.SSLContext;
import java.nio.file.Path;
import java.util.List;

import io.quarkus.scheduler.Scheduled;

@ApplicationScoped
public class ScheduledCertificateReloader {

    @Inject
    SecretsManagerCertificateProvider certProvider;

    @Inject
    SslContextRegistry registry;

    private final List<String> backends = List.of("epm"); // Puedes agregar más alias aquí

    @Scheduled(every = "5m")
    public void reloadCertificates() {
        for (String alias : backends) {
            try {
                Path pem = certProvider.downloadCertToTempFile("cert-" + alias, "cert-" + alias + ".pem");
                SSLContext sslContext = DynamicTrustManagerLoader.loadContextFromPem(pem);
                registry.register(alias, sslContext);
                System.out.println("✅ Certificado recargado para alias: " + alias);
            } catch (Exception e) {
                System.err.println("❌ Error recargando certificado para alias: " + alias);
                e.printStackTrace();
            }
        }
    }
}
