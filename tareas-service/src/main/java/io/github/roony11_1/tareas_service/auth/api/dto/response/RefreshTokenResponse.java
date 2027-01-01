package io.github.roony11_1.tareas_service.auth.api.dto.response;

import java.time.Instant;

public record RefreshTokenResponse(
    String accessToken,
    String refreshToken,
    Instant accessTokenExpiresAt)
{
}
