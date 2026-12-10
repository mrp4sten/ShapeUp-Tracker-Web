package com.mrp4sten.shapeup.framework.adapters.out.security;

import com.mrp4sten.shapeup.application.ports.out.CurrentUserPort;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.JsonString;
import lombok.RequiredArgsConstructor;
import org.eclipse.microprofile.jwt.JsonWebToken;

/**
 * Reads the user from the validated bearer token. application.properties maps the principal to the {@code sub}
 * claim. Keycloak puts {@code email} and {@code name} in the access token through the default "email" and
 * "profile" client scopes. Tests without a real token pass them as security attributes instead.
 */
@ApplicationScoped
@RequiredArgsConstructor
public class OidcCurrentUserAdapter implements CurrentUserPort {

    private final SecurityIdentity identity;

    @Override
    public String id() {
        return identity.getPrincipal().getName();
    }

    @Override
    public String email() {
        return claim("email");
    }

    @Override
    public String name() {
        return claim("name");
    }

    private String claim(String name) {
        if (identity.getPrincipal() instanceof JsonWebToken token) {
            Object value = token.getClaim(name);
            // Depending on the claim, the JWT library hands back a String or a JSON string value
            return value instanceof JsonString json ? json.getString() : value == null ? null : value.toString();
        }
        Object attribute = identity.getAttribute(name);
        return attribute == null ? null : attribute.toString();
    }
}
