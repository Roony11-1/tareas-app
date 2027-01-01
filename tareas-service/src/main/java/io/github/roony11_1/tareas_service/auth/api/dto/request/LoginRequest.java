package io.github.roony11_1.tareas_service.auth.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
    @NotBlank(message = "username is required")
    @Size(max = 50, message = "username must be at most 50 characters")
    String username,

    @NotBlank(message = "password is required")
    @Size(max = 72, message = "password must be at most 72 characters")
    String password)
{
}
