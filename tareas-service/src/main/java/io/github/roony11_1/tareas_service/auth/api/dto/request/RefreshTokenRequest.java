package io.github.roony11_1.tareas_service.auth.api.dto.request;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(
    @NotBlank(message = "refreshToken is required")
    String refreshToken)
{
}
