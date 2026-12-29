package io.github.roony11_1.tareas_service.users.infrastructure.persitence;

import java.util.Optional;

import org.springframework.stereotype.Component;

import io.github.roony11_1.tareas_service.users.core.application.identity.IUserIdentityProvider;
import io.github.roony11_1.tareas_service.users.core.application.identity.UserIdentity;
import io.github.roony11_1.tareas_service.users.core.domain.repository.IUserRepository;

@Component
public class JpaUserIdentityProvider implements IUserIdentityProvider
{
    private final IUserRepository userRepository;

    public JpaUserIdentityProvider(IUserRepository userRepository)
    {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<UserIdentity> findByUsername(String username) 
    {
        return userRepository.findByUsername(username)
            .map(user -> new UserIdentity(user.getId(), user.getStatus()));
    }
}
