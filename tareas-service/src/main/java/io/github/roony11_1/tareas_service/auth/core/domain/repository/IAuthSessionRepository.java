package io.github.roony11_1.tareas_service.auth.core.domain.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.roony11_1.tareas_service.auth.core.domain.models.AuthSession;

public interface IAuthSessionRepository extends JpaRepository<AuthSession, UUID>
{
    
}
