package org.example;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import javax.ws.rs.GET;
import javax.ws.rs.Path;

@Path("/ping")
@RegisterRestClient
public interface TestApiClient {
    @GET
    String ping();
}
