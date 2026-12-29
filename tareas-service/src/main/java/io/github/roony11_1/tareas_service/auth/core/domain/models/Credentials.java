package io.github.roony11_1.tareas_service.auth.core.domain.models;

import java.util.Objects;

public record Credentials(
    String username,
    String password) 
{
    public Credentials
    {
        Objects.requireNonNull(username);
        Objects.requireNonNull(password);

        if (username.isBlank())
            throw new IllegalArgumentException("Username cannot be blank");

        if (password.isBlank())
            throw new IllegalArgumentException("Password cannot be blank");
    }
}