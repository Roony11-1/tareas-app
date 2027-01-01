package io.github.roony11_1.tareas_service.auth.core.application.handlers;

import java.util.List;

import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.stereotype.Service;

import io.github.roony11_1.tareas_service.auth.core.domain.models.LogoutCommand;
import io.github.roony11_1.tareas_service.auth.infrastructure.persistence.OAuth2AuthorizationDao;
import io.github.roony11_1.tareas_service.shared.application.IHandler;
import io.github.roony11_1.tareas_service.shared.security.ICurrentUser;

@Service
public class LogoutHandler implements IHandler<LogoutCommand, Void>
{
    private final OAuth2AuthorizationService authorizations;
    private final OAuth2AuthorizationDao authorizationDao;
    private final ICurrentUser user;

    public LogoutHandler(
        OAuth2AuthorizationService authorizations,
        OAuth2AuthorizationDao authorizationDao,
        ICurrentUser user)
    {
        this.authorizations = authorizations;
        this.authorizationDao = authorizationDao;
        this.user = user;
    }

    @Override
    public Void handle(LogoutCommand command)
    {
        String username = user.username();
        String accessToken = user.accessToken();

        if (command.allSessions())
        {
            revokeAllSessions(username);
            return null;
        }

        OAuth2Authorization authorization = null;

        if (command.refreshToken() != null && !command.refreshToken().isBlank())
            authorization = authorizations.findByToken(
                command.refreshToken(),
                OAuth2TokenType.REFRESH_TOKEN);

        if (authorization == null && accessToken != null && !accessToken.isBlank())
            authorization = authorizations.findByToken(
                accessToken,
                OAuth2TokenType.ACCESS_TOKEN);

        if (authorization == null)
            return null;

        if (!username.equals(authorization.getPrincipalName()))
            return null;

        authorizations.remove(authorization);
        return null;
    }

    private void revokeAllSessions(String username)
    {
        List<String> authorizationIds = authorizationDao.findIdsByPrincipalName(username);

        for (String authorizationId : authorizationIds)
        {
            OAuth2Authorization authorization = authorizations.findById(authorizationId);
            if (authorization != null)
                authorizations.remove(authorization);
        }
    }
}
