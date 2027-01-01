package io.github.roony11_1.tareas_service.auth.core.application.exceptions;

public class UsernameAlreadyExistsException extends RuntimeException
{
    public UsernameAlreadyExistsException(String username)
    {
        super("Username already exists: " + username);
    }
}
