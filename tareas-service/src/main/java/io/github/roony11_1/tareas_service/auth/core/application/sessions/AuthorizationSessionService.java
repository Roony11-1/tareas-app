package io.github.roony11_1.tareas_service.auth.core.application.sessions;

import java.util.List;
import java.util.UUID;

import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.stereotype.Service;

import io.github.roony11_1.tareas_service.auth.infrastructure.persistence.OAuth2AuthorizationDao;

/**
 * Centraliza las operaciones sobre autorizaciones OAuth2 y su DAO.
 */
@Service
public class AuthorizationSessionService
{
    private final OAuth2AuthorizationDao authorizationDao;
    private final OAuth2AuthorizationService authorizationService;

    public AuthorizationSessionService(
        OAuth2AuthorizationDao authorizationDao,
        OAuth2AuthorizationService authorizationService)
    {
        this.authorizationDao = authorizationDao;
        this.authorizationService = authorizationService;
    }

    public void assignUserId(String authorizationId, UUID userId)
    {
        authorizationDao.assignUserId(authorizationId, userId);
    }

    public OAuth2Authorization findByToken(String token, OAuth2TokenType tokenType)
    {
        return authorizationService.findByToken(token, tokenType);
    }

    public boolean belongsToUser(String authorizationId, UUID userId)
    {
        return authorizationDao.existsByIdAndUserId(authorizationId, userId);
    }

    public void revoke(OAuth2Authorization authorization)
    {
        authorizationService.remove(authorization);
    }

    public void revokeAllForUser(UUID userId)
    {
        revokeUserAuthorizations(userId, null);
    }

    public void revokeOtherSessionsForUser(UUID userId, String currentAccessToken)
    {
        String currentAuthorizationId = null;

        if (currentAccessToken != null && !currentAccessToken.isBlank())
        {
            OAuth2Authorization currentAuthorization = authorizationService.findByToken(
                currentAccessToken,
                OAuth2TokenType.ACCESS_TOKEN);

            if (currentAuthorization != null)
                currentAuthorizationId = currentAuthorization.getId();
        }

        revokeUserAuthorizations(userId, currentAuthorizationId);
    }

    private void revokeUserAuthorizations(UUID userId, String excludedAuthorizationId)
    {
        List<String> authorizationIds = authorizationDao.findIdsByUserId(userId);

        for (String authorizationId : authorizationIds)
        {
            if (authorizationId.equals(excludedAuthorizationId))
                continue;

            OAuth2Authorization authorization = authorizationService.findById(authorizationId);

            if (authorization != null)
                authorizationService.remove(authorization);
        }
    }
}
