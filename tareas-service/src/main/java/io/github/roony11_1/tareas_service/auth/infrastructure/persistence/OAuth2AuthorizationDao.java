package io.github.roony11_1.tareas_service.auth.infrastructure.persistence;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.UUID;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;

@Repository
public class OAuth2AuthorizationDao
{
    private final EntityManager entityManager;
    private final JdbcOperations jdbcOperations;

    public OAuth2AuthorizationDao(EntityManager entityManager, JdbcOperations jdbcOperations)
    {
        this.entityManager = entityManager;
        this.jdbcOperations = jdbcOperations;
    }

    public List<String> findIdsByUserId(UUID userId)
    {
        return entityManager.createQuery(
            "select a.id from OAuth2AuthorizationEntity a where a.userId = :userId",
            String.class)
            .setParameter("userId", userId)
            .getResultList();
    }

    public boolean existsByIdAndUserId(String id, UUID userId)
    {
        Long count = entityManager.createQuery(
            "select count(a) from OAuth2AuthorizationEntity a where a.id = :id and a.userId = :userId",
            Long.class)
            .setParameter("id", id)
            .setParameter("userId", userId)
            .getSingleResult();

        return count > 0;
    }

    public void assignUserId(String id, UUID userId)
    {
        jdbcOperations.update(
            "update oauth2_authorization set user_id = ? where id = ?",
            toBytes(userId),
            id);
    }

    private static byte[] toBytes(UUID userId)
    {
        return ByteBuffer.allocate(16)
            .putLong(userId.getMostSignificantBits())
            .putLong(userId.getLeastSignificantBits())
            .array();
    }
}
