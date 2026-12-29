package io.github.roony11_1.tareas_service.users.core.domain.models;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User 
{
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "username", nullable = false)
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