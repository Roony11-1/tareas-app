package io.github.roony11_1.tareas_service.users.core.domain.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.roony11_1.tareas_service.users.core.domain.models.GlobalRole;
import io.github.roony11_1.tareas_service.users.core.domain.models.User;


public interface IUserRepository extends JpaRepository<User, UUID>
{
    Optional<User> findByUsername(String username);
    Optional<User> findById(UUID id);

    boolean existsByUsername(String username);

    boolean existsByRole(GlobalRole role);
}
