package io.github.roony11_1.tareas_service.auth.core.application.handlers;

import java.util.Map;
import java.util.Set;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2RefreshToken;
import org.springframework.security.oauth2.core.OAuth2Token;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AccessTokenAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2RefreshTokenAuthenticationProvider;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2RefreshTokenAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.context.AuthorizationServerContextHolder;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.stereotype.Service;

import io.github.roony11_1.tareas_service.auth.core.application.exceptions.InvalidTokenException;
import io.github.roony11_1.tareas_service.auth.core.application.sessions.AuthorizationSessionService;
import io.github.roony11_1.tareas_service.auth.core.application.tokens.TokenIssuanceService;
import io.github.roony11_1.tareas_service.auth.core.domain.models.AuthenticationResult;
import io.github.roony11_1.tareas_service.auth.core.domain.models.RefreshTokenCommand;
import io.github.roony11_1.tareas_service.users.core.application.identity.IUserIdentityProvider;
import io.github.roony11_1.tareas_service.users.core.application.identity.UserIdentity;

@Service
public class RefreshTokenHandler
{
    private final OAuth2AuthorizationService authorizationService;
    private final AuthenticationProvider refreshTokenProvider;
    private final TokenIssuanceService tokenIssuanceService;
    private final IUserIdentityProvider userIdentityProvider;
    private final AuthorizationSessionService authorizationSessions;

    public RefreshTokenHandler(
        OAuth2AuthorizationService authorizationService,
        OAuth2TokenGenerator<? extends OAuth2Token> tokenGenerator,
        TokenIssuanceService tokenIssuanceService,
        IUserIdentityProvider userIdentityProvider,
        AuthorizationSessionService authorizationSessions)
    {
        this.authorizationService = authorizationService;
        this.refreshTokenProvider = new OAuth2RefreshTokenAuthenticationProvider(
            authorizationService,
            tokenGenerator);
        this.tokenIssuanceService = tokenIssuanceService;
        this.userIdentityProvider = userIdentityProvider;
        this.authorizationSessions = authorizationSessions;
    }

    public AuthenticationResult refresh(RefreshTokenCommand command)
    {
        String refreshToken = command.refreshToken();
        if (refreshToken == null || refreshToken.isBlank())
            throw new InvalidTokenException();

        OAuth2Authorization authorization = authorizationService.findByToken(
            refreshToken,
            OAuth2TokenType.REFRESH_TOKEN);

        if (authorization == null)
            throw new InvalidTokenException();

        OAuth2Authorization.Token<OAuth2RefreshToken> storedRefreshToken = authorization.getRefreshToken();
        if (storedRefreshToken == null || !storedRefreshToken.isActive())
            throw new InvalidTokenException();

        UserIdentity identity = userIdentityProvider.findByUsername(authorization.getPrincipalName())
            .filter(UserIdentity::isActive)
            .orElseThrow(InvalidTokenException::new);

        RegisteredClient client = tokenIssuanceService.getRegisteredClient();
        OAuth2ClientAuthenticationToken clientPrincipal = new OAuth2ClientAuthenticationToken(
            client,
            ClientAuthenticationMethod.NONE,
            null);
        OAuth2RefreshTokenAuthenticationToken refreshRequest = new OAuth2RefreshTokenAuthenticationToken(
            refreshToken,
            clientPrincipal,
            Set.of(),
            Map.of());

        try
        {
            AuthorizationServerContextHolder.setContext(tokenIssuanceService.createAuthorizationServerContext());

            Authentication resultAuthentication = refreshTokenProvider.authenticate(refreshRequest);
            if (!(resultAuthentication instanceof OAuth2AccessTokenAuthenticationToken result))
                throw new InvalidTokenException();

            OAuth2AccessToken accessToken = result.getAccessToken();
            OAuth2RefreshToken newRefreshToken = result.getRefreshToken();

            authorizationSessions.assignUserId(authorization.getId(), identity.id());

            return new AuthenticationResult(
                identity.id(),
                accessToken.getTokenValue(),
                newRefreshToken != null ? newRefreshToken.getTokenValue() : refreshToken,
                accessToken.getExpiresAt());
        }
        catch (AuthenticationException | IllegalArgumentException exception)
        {
            throw new InvalidTokenException();
        }
        finally
        {
            AuthorizationServerContextHolder.resetContext();
        }
    }
}
