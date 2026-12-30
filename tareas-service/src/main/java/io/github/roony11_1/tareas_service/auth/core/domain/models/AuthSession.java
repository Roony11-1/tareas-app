package io.github.roony11_1.tareas_service.auth.core.domain.models;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "auth_sessions")
public class AuthSession
{
    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "refresh_token_hash", nullable = false, unique = true)
    private String refreshTokenHash;

    @Column(name = "created_at", nullable = false)
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    protected AuthSession()
    {
    }

    public AuthSession(
        UUID userId,
        String refreshTokenHash,
        Instant expiresAt)
    {
        if (userId == null)
            throw new IllegalArgumentException("userId is required");
        if (refreshTokenHash == null || refreshTokenHash.isBlank())
            throw new IllegalArgumentException("refreshTokenHash is required");
        if (expiresAt == null)
            throw new IllegalArgumentException("expiresAt is required");

        this.id = UUID.randomUUID();
        this.userId = userId;
        this.refreshTokenHash = refreshTokenHash;
        this.expiresAt = expiresAt;
    }

    public boolean isRevoked()
    {
        return revokedAt != null;
    }

    public boolean isExpired(Instant now)
    {
        return !expiresAt.isAfter(now);
    }

    public boolean isActive(Instant now)
    {
        return !isRevoked() && !isExpired(now);
    }

    public void revoke(Instant now)
    {
        if (isRevoked())
            throw new IllegalStateException("Session is already revoked");

        this.revokedAt = now;
    }

    public void revokeNow()
    {
        revoke(Instant.now());
    }

    public UUID getId()
    {
        return id;
    }

    public UUID getUserId()
    {
        return userId;
    }

    public String getRefreshTokenHash()
    {
        return refreshTokenHash;
    }

    public Instant getCreatedAt()
    {
        return createdAt;
    }

    public Instant getExpiresAt()
    {
        return expiresAt;
    }

    public Instant getRevokedAt()
    {
        return revokedAt;
    }
}