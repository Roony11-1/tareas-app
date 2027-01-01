package io.github.roony11_1.tareas_service.auth.api;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.roony11_1.tareas_service.auth.api.dto.request.LoginRequest;
import io.github.roony11_1.tareas_service.auth.api.dto.request.LogoutRequest;
import io.github.roony11_1.tareas_service.auth.api.dto.request.RefreshTokenRequest;
import io.github.roony11_1.tareas_service.auth.api.dto.request.RegisterRequest;
import io.github.roony11_1.tareas_service.auth.api.dto.response.AuthenticationResponse;
import io.github.roony11_1.tareas_service.auth.api.dto.response.RefreshTokenResponse;
import io.github.roony11_1.tareas_service.auth.api.dto.response.RegisterResponse;
import io.github.roony11_1.tareas_service.auth.core.domain.models.AuthenticationResult;
import io.github.roony11_1.tareas_service.auth.core.domain.models.Credentials;
import io.github.roony11_1.tareas_service.auth.core.domain.models.LogoutCommand;
import io.github.roony11_1.tareas_service.auth.core.domain.models.RefreshTokenCommand;
import io.github.roony11_1.tareas_service.auth.core.domain.models.RegisterUserCommand;
import io.github.roony11_1.tareas_service.shared.application.IHandler;
import io.github.roony11_1.tareas_service.users.core.domain.models.User;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController
{
    private final IHandler<Credentials, AuthenticationResult> authenticateHandler;
    private final IHandler<RegisterUserCommand, User> registerHandler;
    private final IHandler<RefreshTokenCommand, AuthenticationResult> refreshTokenHandler;
    private final IHandler<LogoutCommand, Void> logoutHandler;

    public AuthController(
        IHandler<Credentials, AuthenticationResult> authenticateHandler,
        IHandler<RegisterUserCommand, User> registerHandler,
        IHandler<RefreshTokenCommand, AuthenticationResult> refreshTokenHandler,
        IHandler<LogoutCommand, Void> logoutHandler)
    {
        this.authenticateHandler = authenticateHandler;
        this.registerHandler = registerHandler;
        this.refreshTokenHandler = refreshTokenHandler;
        this.logoutHandler = logoutHandler;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody LoginRequest request)
    {
        AuthenticationResult result = authenticateHandler.handle(
            new Credentials(request.username(), request.password()));

        return ResponseEntity.ok(
            new AuthenticationResponse(
                result.userId(),
                result.accessToken(),
                result.refreshToken(),
                result.accessTokenExpiresAt()));
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request)
    {
        User user = registerHandler.handle(
            new RegisterUserCommand(
                request.username(),
                request.password(),
                request.displayName(),
                request.email()));

        return ResponseEntity.status(HttpStatus.CREATED).body(
            new RegisterResponse(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getEmail(),
                user.getRole().name(),
                user.getStatus().name()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<RefreshTokenResponse> refresh(@Valid @RequestBody RefreshTokenRequest request)
    {
        AuthenticationResult result = refreshTokenHandler.handle(
            new RefreshTokenCommand(request.refreshToken()));

        return ResponseEntity.ok(
            new RefreshTokenResponse(
                result.accessToken(),
                result.refreshToken(),
                result.accessTokenExpiresAt()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
        @Valid @RequestBody(required = false) LogoutRequest request)
    {
        boolean allSessions = request != null && Boolean.TRUE.equals(request.allSessions());
        String refreshToken = request != null ? request.refreshToken() : null;

        logoutHandler.handle(new LogoutCommand(refreshToken, allSessions));

        return ResponseEntity.noContent().build();
    }
}
