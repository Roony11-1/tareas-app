package io.github.roony11_1.tareas_service.auth.api.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
    @NotBlank String username,
    @NotBlank String password)
{
}