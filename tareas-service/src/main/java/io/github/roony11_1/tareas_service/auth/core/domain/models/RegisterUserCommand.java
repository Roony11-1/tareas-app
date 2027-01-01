package io.github.roony11_1.tareas_service.auth.core.domain.models;

public record RegisterUserCommand(
    String username,
    String password,
    String displayName,
    String email)
{
}
