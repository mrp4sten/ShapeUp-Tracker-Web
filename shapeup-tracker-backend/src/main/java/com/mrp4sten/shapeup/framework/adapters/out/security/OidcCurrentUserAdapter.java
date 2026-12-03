package com.mrp4sten.shapeup.framework.adapters.out.security;

import com.mrp4sten.shapeup.application.ports.out.CurrentUserPort;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;

/** Reads the user from the validated bearer token. application.properties maps the principal to the {@code sub} claim. */
@ApplicationScoped
@RequiredArgsConstructor
public class OidcCurrentUserAdapter implements CurrentUserPort {

    private final SecurityIdentity identity;

    @Override
    public String id() {
        return identity.getPrincipal().getName();
    }
}
