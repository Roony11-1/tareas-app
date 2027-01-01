package io.github.roony11_1.tareas_service.auth.core.application.handlers;

import java.util.UUID;

import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.stereotype.Service;

import io.github.roony11_1.tareas_service.auth.core.application.sessions.AuthorizationSessionService;
import io.github.roony11_1.tareas_service.auth.core.domain.models.LogoutCommand;
import io.github.roony11_1.tareas_service.shared.security.ICurrentUser;

@Service
public class LogoutHandler
{
    private final AuthorizationSessionService authorizationSessions;
    private final ICurrentUser user;

    public LogoutHandler(
        AuthorizationSessionService authorizationSessions,
        ICurrentUser user)
    {
        this.authorizationSessions = authorizationSessions;
        this.user = user;
    }

    public void logout(LogoutCommand command)
    {
        UUID userId = user.userId();

        if (command.allSessions())
        {
            authorizationSessions.revokeAllForUser(userId);
            return;
        }

        OAuth2Authorization authorization = null;

        if (command.refreshToken() != null && !command.refreshToken().isBlank())
            authorization = authorizationSessions.findByToken(
                command.refreshToken(),
                OAuth2TokenType.REFRESH_TOKEN);

        if (authorization == null)
        {
            String accessToken = user.accessToken();

            if (accessToken != null && !accessToken.isBlank())
                authorization = authorizationSessions.findByToken(
                    accessToken,
                    OAuth2TokenType.ACCESS_TOKEN);
        }

        if (authorization == null)
            return;

        if (!authorizationSessions.belongsToUser(authorization.getId(), userId))
            return;

        authorizationSessions.revoke(authorization);
    }
}
