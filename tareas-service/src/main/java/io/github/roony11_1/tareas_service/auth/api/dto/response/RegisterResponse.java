package io.github.roony11_1.tareas_service.auth.api.dto.response;

import java.util.UUID;

public record RegisterResponse(
    UUID id,
    String username,
    String displayName,
    String email,
    String role,
    String status)
{
}
