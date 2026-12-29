package io.github.roony11_1.tareas_service.auth.api;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.roony11_1.tareas_service.auth.api.dto.AuthenticationResponse;
import io.github.roony11_1.tareas_service.auth.api.dto.LoginRequest;
import io.github.roony11_1.tareas_service.auth.core.application.handlers.AuthenticateHandler;
import io.github.roony11_1.tareas_service.auth.core.domain.models.AuthenticationResult;
import io.github.roony11_1.tareas_service.auth.core.domain.models.Credentials;
import io.swagger.v3.oas.annotations.parameters.RequestBody;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController
{
    private final AuthenticateHandler authenticateHandler;

    public AuthController(AuthenticateHandler authenticateHandler)
    {
        this.authenticateHandler = authenticateHandler;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody LoginRequest request)
    {
        AuthenticationResult result = authenticateHandler.handle(new Credentials(request.username(), request.password()));

        return ResponseEntity.ok(
            new AuthenticationResponse(
                result.userId(),
                result.accessToken(),
                result.refreshToken(),
                result.accessTokenExpiresAt()));
    }
}