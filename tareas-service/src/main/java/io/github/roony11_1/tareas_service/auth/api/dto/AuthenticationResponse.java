package io.github.roony11_1.tareas_service.auth.api.dto;

import java.time.Instant;
import java.util.UUID;

public record AuthenticationResponse(
    UUID userId,
    String accessToken,
    String refreshToken,
    Instant accessTokenExpiresAt)
{
}