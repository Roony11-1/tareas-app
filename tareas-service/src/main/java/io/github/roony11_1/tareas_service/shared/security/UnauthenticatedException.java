package io.github.roony11_1.tareas_service.shared.security;

public class UnauthenticatedException extends RuntimeException
{
    public UnauthenticatedException(String message)
    {
        super(message);
    }
}
