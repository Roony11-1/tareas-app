package io.github.roony11_1.tareas_service.auth.core.application.handlers;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.roony11_1.tareas_service.auth.api.dto.request.ChangePasswordRequest;
import io.github.roony11_1.tareas_service.auth.core.application.crypto.PasswordHasher;
import io.github.roony11_1.tareas_service.auth.core.application.exceptions.InvalidCredentialsException;
import io.github.roony11_1.tareas_service.auth.core.application.sessions.AuthorizationSessionService;
import io.github.roony11_1.tareas_service.auth.core.domain.repository.IStoredCredentialsRepository;
import io.github.roony11_1.tareas_service.shared.security.ICurrentUser;

@Service
public class ChangePasswordHandler
{
    private final ICurrentUser currentUser;
    private final IStoredCredentialsRepository credentialsRepository;
    private final AuthorizationSessionService authorizationSessions;
    private final PasswordHasher passwordHasher;

    public ChangePasswordHandler(
        ICurrentUser currentUser,
        IStoredCredentialsRepository credentialsRepository,
        AuthorizationSessionService authorizationSessions,
        PasswordHasher passwordHasher)
    {
        this.currentUser = currentUser;
        this.credentialsRepository = credentialsRepository;
        this.authorizationSessions = authorizationSessions;
        this.passwordHasher = passwordHasher;
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request)
    {
        var userId = currentUser.userId();

        var credentials = credentialsRepository.findById(userId)
            .orElseThrow(InvalidCredentialsException::new);

        if (!passwordHasher.verify(request.currentPassword(), credentials.getPasswordHash()))
            throw new InvalidCredentialsException();

        credentials.changePassword(passwordHasher.hash(request.newPassword()));

        authorizationSessions.revokeOtherSessionsForUser(userId, currentUser.accessToken());
    }
}
