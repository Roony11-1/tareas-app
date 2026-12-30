package io.github.roony11_1.tareas_service.auth.core.application.handlers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
import io.github.roony11_1.tareas_service.users.core.domain.models.UserStatus;

@ExtendWith(MockitoExtension.class)
public class AuthenticateHandlerTest
{
    private static final String USERNAME = "ricardo";
    private static final String PASSWORD = "password123";
    private static final String PASSWORD_HASH = "hashed-password";
    private static final String OTHER_PASSWORD_HASH = "hashed-other-password";

    private static final String ACCESS_TOKEN = "access-token-value";
    private static final String REFRESH_TOKEN = "refresh-token-value";
    private static final String REFRESH_TOKEN_HASH = "refresh-token-hash-value";

    @Mock
    private IStoredCredentialsRepository credentialsRepository;
    @Mock
    private IAuthSessionRepository sessionRepository;
    @Mock
    private IUserIdentityProvider userIdentityProvider;
    @Mock
    private PasswordHasher passwordHasher;
    @Mock
    private ITokenProvider tokenProvider;

    @Captor
    private ArgumentCaptor<AuthSession> sessionCaptor;

    @InjectMocks
    private AuthenticateHandler handler;

    // ------------------------------------------------------------------
    // Failure paths
    // ------------------------------------------------------------------

    @Test
    void shouldThrowWhenUserDoesNotExist()
    {
        // Arrange
        Credentials credentials = validCredentials();

        when(userIdentityProvider.findByUsername(USERNAME))
            .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(InvalidCredentialsException.class, () -> handler.handle(credentials));

        // Verify: no further collaborators touched
        verifyNoInteractions(credentialsRepository, passwordHasher, tokenProvider, sessionRepository);
    }

    @Test
    void shouldThrowWhenCredentialsDoNotExist()
    {
        // Arrange
        UUID userId = UUID.randomUUID();
        Credentials credentials = validCredentials();

        when(userIdentityProvider.findByUsername(USERNAME))
            .thenReturn(Optional.of(activeUser(userId)));
        when(credentialsRepository.findById(userId))
            .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(InvalidCredentialsException.class, () -> handler.handle(credentials));

        // Verify: password is not checked and no session/token is produced
        verifyNoInteractions(passwordHasher, tokenProvider, sessionRepository);
    }

    @Test
    void shouldThrowWhenPasswordIsInvalid()
    {
        // Arrange
        UUID userId = UUID.randomUUID();
        Credentials credentials = validCredentials();
        StoredCredentials storedCredentials = new StoredCredentials(userId, OTHER_PASSWORD_HASH);

        when(userIdentityProvider.findByUsername(USERNAME))
            .thenReturn(Optional.of(activeUser(userId)));
        when(credentialsRepository.findById(userId))
            .thenReturn(Optional.of(storedCredentials));
        when(passwordHasher.verify(PASSWORD, OTHER_PASSWORD_HASH))
            .thenReturn(false);

        // Act & Assert
        assertThrows(InvalidCredentialsException.class, () -> handler.handle(credentials));

        // Verify: no token issued, no session persisted
        verifyNoInteractions(tokenProvider, sessionRepository);
    }

    @Test
    void shouldThrowWhenUserIsDisabled()
    {
        // Arrange
        UUID userId = UUID.randomUUID();
        Credentials credentials = validCredentials();
        StoredCredentials storedCredentials = new StoredCredentials(userId, PASSWORD_HASH);
        UserIdentity disabledUser = new UserIdentity(userId, UserStatus.DISABLED);

        when(userIdentityProvider.findByUsername(USERNAME))
            .thenReturn(Optional.of(disabledUser));
        when(credentialsRepository.findById(userId))
            .thenReturn(Optional.of(storedCredentials));
        when(passwordHasher.verify(PASSWORD, PASSWORD_HASH))
            .thenReturn(true);

        // Act & Assert
        assertThrows(InvalidCredentialsException.class, () -> handler.handle(credentials));

        // Verify: no token issued, no session persisted
        verifyNoInteractions(tokenProvider, sessionRepository);
    }

    // ------------------------------------------------------------------
    // Happy path
    // ------------------------------------------------------------------

    @Test
    void shouldReturnTokensAndPersistSessionWhenCredentialsAreValid()
    {
        // Arrange
        UUID userId = UUID.randomUUID();
        Credentials credentials = validCredentials();
        StoredCredentials storedCredentials = new StoredCredentials(userId, PASSWORD_HASH);

        Instant accessTokenExpiresAt = Instant.now().plusSeconds(900);
        Instant refreshTokenExpiresAt = Instant.now().plusSeconds(86_400);

        IssuedTokens issuedTokens = new IssuedTokens(
            ACCESS_TOKEN,
            REFRESH_TOKEN,
            REFRESH_TOKEN_HASH,
            accessTokenExpiresAt,
            refreshTokenExpiresAt);

        when(userIdentityProvider.findByUsername(USERNAME))
            .thenReturn(Optional.of(activeUser(userId)));
        when(credentialsRepository.findById(userId))
            .thenReturn(Optional.of(storedCredentials));
        when(passwordHasher.verify(PASSWORD, PASSWORD_HASH))
            .thenReturn(true);
        when(tokenProvider.issue(userId))
            .thenReturn(issuedTokens);

        // Act
        AuthenticationResult result = handler.handle(credentials);

        // Assert: returned result
        assertNotNull(result);
        assertEquals(userId, result.userId());
        assertEquals(ACCESS_TOKEN, result.accessToken());
        assertEquals(REFRESH_TOKEN, result.refreshToken());
        assertEquals(accessTokenExpiresAt, result.accessTokenExpiresAt());

        // Assert: session persisted with correct data
        verify(sessionRepository).save(sessionCaptor.capture());
        AuthSession savedSession = sessionCaptor.getValue();

        assertEquals(userId, savedSession.getUserId());
        assertEquals(REFRESH_TOKEN_HASH, savedSession.getRefreshTokenHash());
        assertEquals(refreshTokenExpiresAt, savedSession.getExpiresAt());
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private Credentials validCredentials()
    {
        return new Credentials(USERNAME, PASSWORD);
    }

    private UserIdentity activeUser(UUID id)
    {
        return new UserIdentity(id, UserStatus.ACTIVE);
    }
}