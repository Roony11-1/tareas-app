package io.github.roony11_1.tareas_service.auth.core.application.tokens;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClaimAccessor;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2RefreshToken;
import org.springframework.security.oauth2.core.OAuth2Token;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.context.AuthorizationServerContext;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat;
import org.springframework.security.oauth2.server.authorization.token.DefaultOAuth2TokenContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.stereotype.Service;

import io.github.roony11_1.tareas_service.auth.core.application.exceptions.InvalidCredentialsException;
import io.github.roony11_1.tareas_service.auth.core.application.sessions.AuthorizationSessionService;
import io.github.roony11_1.tareas_service.auth.core.domain.models.AuthenticationResult;
import io.github.roony11_1.tareas_service.users.core.application.identity.IUserIdentityProvider;
import io.github.roony11_1.tareas_service.users.core.application.identity.UserIdentity;

/**
 * Emite tokens OAuth2 a través del Authorization Server (token generator y
 * authorization service de Spring Authorization Server) para el flujo de
 * autenticación propio de la SPA.
 */
@Service
public class TokenIssuanceService
{
    public static final AuthorizationGrantType PASSWORD_GRANT = new AuthorizationGrantType("password");

    private final RegisteredClientRepository registeredClientRepository;
    private final OAuth2AuthorizationService authorizationService;
    private final OAuth2TokenGenerator<? extends OAuth2Token> tokenGenerator;
    private final AuthorizationServerSettings authorizationServerSettings;
    private final IUserIdentityProvider userIdentityProvider;
    private final AuthorizationSessionService authorizationSessions;
    private final String clientId;

    public TokenIssuanceService(
        RegisteredClientRepository registeredClientRepository,
        OAuth2AuthorizationService authorizationService,
        OAuth2TokenGenerator<? extends OAuth2Token> tokenGenerator,
        AuthorizationServerSettings authorizationServerSettings,
        IUserIdentityProvider userIdentityProvider,
        AuthorizationSessionService authorizationSessions,
        @Value("${app.auth.client-id:tareas-web}") String clientId)
    {
        this.registeredClientRepository = registeredClientRepository;
        this.authorizationService = authorizationService;
        this.tokenGenerator = tokenGenerator;
        this.authorizationServerSettings = authorizationServerSettings;
        this.userIdentityProvider = userIdentityProvider;
        this.authorizationSessions = authorizationSessions;
        this.clientId = clientId;
    }

    public AuthenticationResult issueForPasswordAuthentication(Authentication authentication)
    {
        RegisteredClient client = getRegisteredClient();
        Set<String> scopes = client.getScopes();

        String username = authentication.getName();
        UserIdentity identity = userIdentityProvider.findByUsername(username)
            .filter(UserIdentity::isActive)
            .orElseThrow(InvalidCredentialsException::new);

        DefaultOAuth2TokenContext.Builder contextBuilder = DefaultOAuth2TokenContext.builder()
            .registeredClient(client)
            .principal(authentication)
            .authorizationServerContext(createAuthorizationServerContext())
            .authorizedScopes(scopes)
            .authorizationGrantType(PASSWORD_GRANT);

        OAuth2Authorization.Builder authorizationBuilder = OAuth2Authorization
            .withRegisteredClient(client)
            .id(UUID.randomUUID().toString())
            .principalName(username)
            .authorizationGrantType(PASSWORD_GRANT)
            .authorizedScopes(scopes)
            .attribute(Principal.class.getName(), authentication);

        OAuth2AccessToken accessToken = generateAccessToken(contextBuilder, authorizationBuilder, scopes);
        OAuth2RefreshToken refreshToken = generateRefreshToken(contextBuilder, authorizationBuilder);

        OAuth2Authorization authorization = authorizationBuilder.build();
        authorizationService.save(authorization);
        authorizationSessions.assignUserId(authorization.getId(), identity.id());

        return new AuthenticationResult(
            identity.id(),
            accessToken.getTokenValue(),
            refreshToken.getTokenValue(),
            accessToken.getExpiresAt());
    }

    public AuthorizationServerContext createAuthorizationServerContext()
    {
        return new AuthorizationServerContext()
        {
            @Override
            public String getIssuer()
            {
                return authorizationServerSettings.getIssuer();
            }

            @Override
            public AuthorizationServerSettings getAuthorizationServerSettings()
            {
                return authorizationServerSettings;
            }
        };
    }

    public RegisteredClient getRegisteredClient()
    {
        RegisteredClient client = registeredClientRepository.findByClientId(clientId);
        if (client == null)
            throw new IllegalStateException("Registered client not found: " + clientId);
        return client;
    }

    private OAuth2AccessToken generateAccessToken(
        DefaultOAuth2TokenContext.Builder contextBuilder,
        OAuth2Authorization.Builder authorizationBuilder,
        Set<String> scopes)
    {
        OAuth2Token generated = tokenGenerator.generate(
            contextBuilder.tokenType(OAuth2TokenType.ACCESS_TOKEN).build());

        if (generated == null)
            throw new IllegalStateException("Token generator failed to generate the access token");

        OAuth2AccessToken accessToken = new OAuth2AccessToken(
            OAuth2AccessToken.TokenType.BEARER,
            generated.getTokenValue(),
            generated.getIssuedAt(),
            generated.getExpiresAt(),
            scopes);

        authorizationBuilder.token(accessToken, metadata -> {
            if (generated instanceof ClaimAccessor claimAccessor)
                metadata.put(OAuth2Authorization.Token.CLAIMS_METADATA_NAME, claimAccessor.getClaims());

            metadata.put(OAuth2Authorization.Token.INVALIDATED_METADATA_NAME, false);
            metadata.put(OAuth2TokenFormat.class.getName(), OAuth2TokenFormat.SELF_CONTAINED.getValue());
        });

        return accessToken;
    }

    private OAuth2RefreshToken generateRefreshToken(
        DefaultOAuth2TokenContext.Builder contextBuilder,
        OAuth2Authorization.Builder authorizationBuilder)
    {
        OAuth2Token generated = tokenGenerator.generate(
            contextBuilder.tokenType(OAuth2TokenType.REFRESH_TOKEN).build());

        if (!(generated instanceof OAuth2RefreshToken refreshToken))
            throw new IllegalStateException("Token generator failed to generate the refresh token");

        authorizationBuilder.refreshToken(refreshToken);

        return refreshToken;
    }
}
