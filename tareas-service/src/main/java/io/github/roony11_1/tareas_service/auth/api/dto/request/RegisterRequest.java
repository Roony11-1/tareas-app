package io.github.roony11_1.tareas_service.auth.api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotBlank(message = "username is required")
    @Size(min = 3, max = 50, message = "username must be between 3 and 50 characters")
    @Pattern(regexp = "[a-zA-Z0-9._-]+", message = "username contains invalid characters")
    String username,

    @NotBlank(message = "password is required")
    @Size(min = 8, max = 72, message = "password must be between 8 and 72 characters")
    String password,

    @Size(max = 100, message = "displayName must be at most 100 characters")
    String displayName,

    @Email(message = "email must be a valid address")
    @Size(max = 255, message = "email must be at most 255 characters")
    String email)
{
}
