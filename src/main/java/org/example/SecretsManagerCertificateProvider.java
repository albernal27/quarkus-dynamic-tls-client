package org.example;

import jakarta.enterprise.context.ApplicationScoped;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import java.nio.file.*;
import java.util.Base64;

@ApplicationScoped
public class SecretsManagerCertificateProvider {

    public Path downloadCertToTempFile(String secretName, String fileName) throws Exception {
        SecretsManagerClient client = SecretsManagerClient.create();
        var value = client.getSecretValue(GetSecretValueRequest.builder()
            .secretId(secretName)
            .build());

        byte[] certBytes = value.secretString().startsWith("-----BEGIN")
            ? value.secretString().getBytes()
            : Base64.getDecoder().decode(value.secretString());

        Path tempFile = Paths.get("/tmp", fileName);
        Files.write(tempFile, certBytes);
        return tempFile;
    }
}
