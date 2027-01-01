package io.github.roony11_1.tareas_service.auth.infrastructure.persistence;

import java.util.UUID;

import org.hibernate.annotations.Immutable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Proyeccion de solo lectura de la tabla gestionada por Spring Authorization
 * Server. No se persiste ni modifica mediante JPA: la escritura y eliminacion
 * siguen siendo responsabilidad de OAuth2AuthorizationService.
 */
@Entity
@Immutable
@Table(name = "oauth2_authorization")
public class OAuth2AuthorizationEntity
{
    @Id
    @Column(name = "id", nullable = false, length = 100)
    private String id;

    @Column(name = "principal_name", nullable = false, length = 200)
    private String principalName;

    @Column(name = "user_id")
    private UUID userId;

    protected OAuth2AuthorizationEntity()
    {
    }

    public String getId()
    {
        return id;
    }

    public String getPrincipalName()
    {
        return principalName;
    }

    public UUID getUserId()
    {
        return userId;
    }
}
