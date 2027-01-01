package io.github.roony11_1.tareas_service.auth.core.application.exceptions;

public class InvalidTokenException extends RuntimeException
{
    public InvalidTokenException()
    {
        super("Invalid or expired token");
    }
}
