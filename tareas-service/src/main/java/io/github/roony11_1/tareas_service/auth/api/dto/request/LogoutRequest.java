package io.github.roony11_1.tareas_service.auth.api.dto.request;

public record LogoutRequest(
    String refreshToken,
    Boolean allSessions)
{
}
