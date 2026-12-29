package io.github.roony11_1.tareas_service.auth.core.application.handlers;

import java.time.Instant;

import org.springframework.stereotype.Service;

import io.github.roony11_1.tareas_service.auth.core.application.crypto.PasswordHasher;
import io.github.roony11_1.tareas_service.auth.core.application.exceptions.InvalidCredentialsException;
import io.github.roony11_1.tareas_service.auth.core.application.tokens.ITokenProvider;
import io.github.roony11_1.tareas_service.auth.core.application.tokens.IssuedTokens;
import io.github.roony11_1.tareas_service.auth.core.domain.models.AuthSession;
import io.github.roony11_1.tareas_service.auth.core.domain.models.AuthenticationResult;
import io.github.roony11_1.tareas_service.auth.core.domain.models.Credentials;
import io.github.roony11_1.tareas_service.auth.core.domain.models.StoredCredentials;
import io.github.roony11_1.tareas_service.auth.core.domain.repository.IAuthSessionRepository;
import io.github.roony11_1.tareas_service.auth.core.domain.repository.IStoredCredentialsRepository;
import io.github.roony11_1.tareas_service.users.core.application.identity.IUserIdentityProvider;
import io.github.roony11_1.tareas_service.users.core.application.identity.UserIdentity;

@Service
public class AuthenticateHandler 
{
    private final IStoredCredentialsRepository credentialsRepository;
    private final IAuthSessionRepository sessionRepository;
    private final IUserIdentityProvider userIdentityProvider;
    private final PasswordHasher passwordHasher;
    private final ITokenProvider tokenProvider;

    public AuthenticateHandler(
        IStoredCredentialsRepository credentialsRepository,
        IAuthSessionRepository sessionRepository,
        IUserIdentityProvider userIdentityProvider,
        PasswordHasher passwordHasher,
        ITokenProvider tokenProvider)
    {
        this.credentialsRepository = credentialsRepository;
        this.sessionRepository = sessionRepository;
        this.userIdentityProvider = userIdentityProvider;
        this.passwordHasher = passwordHasher;
        this.tokenProvider = tokenProvider;
    }

    public AuthenticationResult handle(Credentials credentials)
    {
        UserIdentity userIdentity = userIdentityProvider
            .findByUsername(credentials.username())
            .orElseThrow(InvalidCredentialsException::new);

        StoredCredentials storedCredentials = credentialsRepository
            .findById(userIdentity.id())
            .orElseThrow(InvalidCredentialsException::new);

        if (!passwordHasher.verify(credentials.password(), storedCredentials.getPasswordHash()))
            throw new InvalidCredentialsException();

        if (!userIdentity.isActive())
            throw new InvalidCredentialsException();

        IssuedTokens tokens = tokenProvider.issue(userIdentity.id());

        AuthSession session = new AuthSession(
            userIdentity.id(), 
            tokens.refreshTokenHash(), 
            Instant.now(), 
            tokens.refreshTokenExpiresAt());

        sessionRepository.save(session);

        return new AuthenticationResult(
            userIdentity.id(),
            tokens.accessToken(),
            tokens.refreshToken(),
            tokens.accessTokenExpiresAt());
    }
}