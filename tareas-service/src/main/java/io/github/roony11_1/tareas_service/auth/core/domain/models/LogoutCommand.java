package io.github.roony11_1.tareas_service.auth.core.domain.models;

public record LogoutCommand(
    String refreshToken,
    boolean allSessions)
{
}
