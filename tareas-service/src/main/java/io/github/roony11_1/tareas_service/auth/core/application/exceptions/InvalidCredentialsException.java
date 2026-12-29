package io.github.roony11_1.tareas_service.auth.core.application.exceptions;

public class InvalidCredentialsException extends RuntimeException
{
    public InvalidCredentialsException()
    {
        super("Invalid username or password");
    }
}