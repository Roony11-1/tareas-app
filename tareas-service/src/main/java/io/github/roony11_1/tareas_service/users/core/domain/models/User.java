package io.github.roony11_1.tareas_service.users.core.domain.models;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User
{
    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GlobalRole role;

    @Column(name = "display_name", length = 100)
    private String displayName;

    @Column(length = 255, unique = true)
    private String email;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected User()
    {
    }

    public User(String username, UserStatus status)
    {
        this(username, null, null, GlobalRole.USER, status);
    }

    public User(
        String username,
        String displayName,
        String email,
        GlobalRole role,
        UserStatus status)
    {
        if (username == null || username.isBlank())
            throw new IllegalArgumentException("username is required");

        this.id = UUID.randomUUID();
        this.username = username;
        this.displayName = normalizeOptional(displayName);
        this.email = normalizeOptional(email);
        this.role = Objects.requireNonNull(role, "role is required");
        this.status = Objects.requireNonNull(status, "status is required");
        this.createdAt = Instant.now();
    }

    public static User register(String username, String displayName, String email)
    {
        return new User(username, displayName, email, GlobalRole.USER, UserStatus.ACTIVE);
    }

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

    public GlobalRole getRole()
    {
        return role;
    }

    public String getDisplayName()
    {
        return displayName;
    }

    public String getEmail()
    {
        return email;
    }

    public Instant getCreatedAt()
    {
        return createdAt;
    }

    public Instant getDeletedAt()
    {
        return deletedAt;
    }

    public boolean isActive()
    {
        return status == UserStatus.ACTIVE && deletedAt == null;
    }

    private static String normalizeOptional(String value)
    {
        if (value == null)
            return null;

        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
