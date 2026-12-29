package io.github.roony11_1.tareas_service.auth.core.domain.models;

import java.time.Instant;
import java.util.UUID;

public record AuthenticationResult(
    UUID userId,
    String accessToken,
    String refreshToken,
    Instant accessTokenExpiresAt)
{
    
}