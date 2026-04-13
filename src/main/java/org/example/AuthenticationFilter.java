package org.example;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class AuthenticationFilter implements ContainerRequestFilter {

    // Hardcoded credentials for your university demo
    private static final String VALID_USER = "admin";
    private static final String VALID_PASS = "admin123";

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        // Grab the Authorization header from the incoming request
        if (requestContext.getMethod().equalsIgnoreCase("OPTIONS")) {
            requestContext.abortWith(Response.status(Response.Status.OK).build());
            return;
        }

        String authHeader = requestContext.getHeaderString(HttpHeaders.AUTHORIZATION);

        // If there's no header or it's not Basic Auth, kick them out
        if (authHeader == null || !authHeader.toLowerCase().startsWith("basic ")) {
            abortWithUnauthorized(requestContext);
            return;
        }

        // The browser/client sends credentials as a Base64 encoded string (e.g., "YWRtaW46YWRtaW4xMjM=")
        // We need to decode it back into "username:password"
        String base64Credentials = authHeader.substring("Basic ".length()).trim();
        byte[] credDecoded = Base64.getDecoder().decode(base64Credentials);
        String credentials = new String(credDecoded, StandardCharsets.UTF_8);

        // Split the decoded string into the username and password variables
        final String[] values = credentials.split(":", 2);
        if (values.length != 2) {
            abortWithUnauthorized(requestContext);
            return;
        }

        String username = values[0];
        String password = values[1];

        // Check if they match our valid credentials
        if (!VALID_USER.equals(username) || !VALID_PASS.equals(password)) {
            abortWithUnauthorized(requestContext);
        }
    }

    private void abortWithUnauthorized(ContainerRequestContext requestContext) {
        // Block the request and send back a 401 Unauthorized status
        requestContext.abortWith(
                Response.status(Response.Status.UNAUTHORIZED)
                        .header(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"Translator API\"")
                        .entity("Access denied: Invalid credentials.")
                        .build());
    }
}