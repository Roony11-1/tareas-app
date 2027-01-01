package io.github.roony11_1.tareas_service.users.core.application.identity;

import java.util.Optional;

import io.github.roony11_1.tareas_service.users.core.domain.models.User;

public interface IUserIdentityProvider 
{
    Optional<UserIdentity> findByUsername(String username);

    boolean existsByUsername(String username);

    User register(String username, String displayName, String email);
}
