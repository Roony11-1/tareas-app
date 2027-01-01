package io.github.roony11_1.tareas_service.auth.core.domain.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "auth_credentials")
public class StoredCredentials
{
    @Id
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    protected StoredCredentials()
    {
        
    }

    public StoredCredentials(UUID userId, String passwordHash)
    {
        this.userId = userId;
        this.passwordHash = passwordHash;
    }

    public void changePassword(String passwordHash)
    {
        this.passwordHash = Objects.requireNonNull(passwordHash,"passwordHash is required");
    }

    public UUID getUserId()
    {
        return userId;
    }

    public String getPasswordHash()
    {
        return passwordHash;
    }
}