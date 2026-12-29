package io.github.roony11_1.tareas_service.users.core.domain.models;

import java.util.UUID;

public class User 
{
    private UUID id;

    private String username;

    private UserStatus status;

    public UUID getId()
    {
        return id;
    }

    public String getUsername()
    {
        return username;
    }

    public UserStatus getStatus()
    {
        return status;
    }
}