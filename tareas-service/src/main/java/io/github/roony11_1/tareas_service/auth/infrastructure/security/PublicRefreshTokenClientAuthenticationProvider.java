package io.github.roony11_1.tareas_service.auth.infrastructure.security;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.util.Assert;

/**
 * Autentica al cliente p�blico en peticiones refresh_token del endpoint
 * est�ndar sin exigir PKCE (el soporte por defecto de SAS solo cubre
 * authorization_code + PKCE para ClientAuthenticationMethod.NONE).
 */
public class PublicRefreshTokenClientAuthenticationProvider implements AuthenticationProvider
{
    private final RegisteredClientRepository registeredClientRepository;

    public PublicRefreshTokenClientAuthenticationProvider(RegisteredClientRepository registeredClientRepository)
    {
        Assert.notNull(registeredClientRepository, "registeredClientRepository cannot be null");
        this.registeredClientRepository = registeredClientRepository;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException
    {
        OAuth2ClientAuthenticationToken clientAuthentication = (OAuth2ClientAuthenticationToken) authentication;

        if (!ClientAuthenticationMethod.NONE.equals(clientAuthentication.getClientAuthenticationMethod()))
            return null;

        Object grantType = clientAuthentication.getAdditionalParameters().get("grant_type");
        if (!AuthorizationGrantType.REFRESH_TOKEN.getValue().equals(grantType))
            return null;

        String clientId = clientAuthentication.getPrincipal().toString();
        RegisteredClient registeredClient = registeredClientRepository.findByClientId(clientId);
        if (registeredClient == null)
            throw invalidClient("Unknown client");

        if (!registeredClient.getClientAuthenticationMethods().contains(ClientAuthenticationMethod.NONE))
            throw invalidClient("Client is not registered as a public client");

        if (!registeredClient.getAuthorizationGrantTypes().contains(AuthorizationGrantType.REFRESH_TOKEN))
            throw invalidClient("Client is not authorized for refresh_token grant");

        return new OAuth2ClientAuthenticationToken(
            registeredClient,
            ClientAuthenticationMethod.NONE,
            null);
    }

    @Override
    public boolean supports(Class<?> authentication)
    {
        return OAuth2ClientAuthenticationToken.class.isAssignableFrom(authentication);
    }

    private static OAuth2AuthenticationException invalidClient(String description)
    {
        return new OAuth2AuthenticationException(
            new OAuth2Error("invalid_client", description, null));
    }
}
