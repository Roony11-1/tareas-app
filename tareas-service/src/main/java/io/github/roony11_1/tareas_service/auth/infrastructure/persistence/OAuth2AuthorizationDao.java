package io.github.roony11_1.tareas_service.auth.infrastructure.persistence;

import java.util.List;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;

@Repository
public class OAuth2AuthorizationDao
{
    private final EntityManager entityManager;

    public OAuth2AuthorizationDao(EntityManager entityManager)
    {
        this.entityManager = entityManager;
    }

    public List<String> findIdsByPrincipalName(String principalName)
    {
        return entityManager.createQuery(
            "select a.id from OAuth2AuthorizationEntity a where a.principalName = :principalName",
            String.class)
            .setParameter("principalName", principalName)
            .getResultList();
    }
}
