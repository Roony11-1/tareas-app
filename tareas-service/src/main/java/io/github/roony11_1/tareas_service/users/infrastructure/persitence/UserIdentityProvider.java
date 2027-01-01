package io.github.roony11_1.tareas_service.users.infrastructure.persitence;

import java.util.Optional;

import org.springframework.stereotype.Component;

import io.github.roony11_1.tareas_service.users.core.application.identity.IUserIdentityProvider;
import io.github.roony11_1.tareas_service.users.core.application.identity.UserIdentity;
import io.github.roony11_1.tareas_service.users.core.domain.models.User;
import io.github.roony11_1.tareas_service.users.core.domain.repository.IUserRepository;

@Component
public class UserIdentityProvider implements IUserIdentityProvider
{
    private final IUserRepository userRepository;

    public UserIdentityProvider(IUserRepository userRepository)
    {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<UserIdentity> findByUsername(String username)
    {
        return userRepository.findByUsername(username)
            .map(user -> new UserIdentity(
                user.getId(),
                user.getUsername(),
                user.getStatus(),
                user.getRole()));
    }

    @Override
    public boolean existsByUsername(String username)
    {
        return userRepository.existsByUsername(username);
    }

    @Override
    public User register(String username, String displayName, String email)
    {
        User user = User.register(username, displayName, email);

        return userRepository.save(user);
    }
}
