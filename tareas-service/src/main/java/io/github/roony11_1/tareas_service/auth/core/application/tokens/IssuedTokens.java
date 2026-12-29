package io.github.roony11_1.tareas_service.auth.core.application.tokens;

import java.time.Instant;

public record IssuedTokens(
    String accessToken,
    String refreshToken,
    String refreshTokenHash,
    Instant accessTokenExpiresAt,
    Instant refreshTokenExpiresAt)
{
}
