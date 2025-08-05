package org.example;

import jakarta.enterprise.context.ApplicationScoped;
import javax.net.ssl.SSLContext;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class SslContextRegistry {

    private final ConcurrentHashMap<String, SSLContext> contexts = new ConcurrentHashMap<>();

    public void register(String alias, SSLContext context) {
        contexts.put(alias, context);
    }

    public SSLContext getSslContext(String alias) {
        return contexts.get(alias);
    }
}
