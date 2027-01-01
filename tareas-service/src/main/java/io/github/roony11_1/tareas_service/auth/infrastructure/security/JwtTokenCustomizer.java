package io.github.roony11_1.tareas_service.auth.infrastructure.security;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.stereotype.Component;

import io.github.roony11_1.tareas_service.users.core.application.identity.IUserIdentityProvider;
import io.github.roony11_1.tareas_service.users.core.application.identity.UserIdentity;

@Component
public class JwtTokenCustomizer implements OAuth2TokenCustomizer<JwtEncodingContext>
{
    private final IUserIdentityProvider userIdentityProvider;

    public JwtTokenCustomizer(IUserIdentityProvider userIdentityProvider)
    {
        this.userIdentityProvider = userIdentityProvider;
    }

    @Override
    public void customize(JwtEncodingContext context)
    {
        if (!OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType()))
            return;

        context.getJwsHeader().algorithm(MacAlgorithm.HS256);

        String username = context.getPrincipal().getName();

        context.getClaims().claim("username", username);
        context.getClaims().claim("authorities", new ArrayList<>(List.of("ROLE_USER")));

        userIdentityProvider.findByUsername(username).ifPresent(identity -> addUserClaims(context, identity));
    }

    private void addUserClaims(JwtEncodingContext context, UserIdentity identity)
    {
        String role = identity.role().name();

        context.getClaims().subject(identity.id().toString());
        context.getClaims().claim("uid", identity.id().toString());
        context.getClaims().claim("role", role);
        context.getClaims().claim("authorities", new ArrayList<>(List.of("ROLE_" + role)));
    }
}
