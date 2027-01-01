package io.github.roony11_1.tareas_service.users.core.application.identity;

import java.util.Optional;

public interface IUserIdentityProvider 
{
    Optional<UserIdentity> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean hasAdmin();
}
