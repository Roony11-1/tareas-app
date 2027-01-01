package io.github.roony11_1.tareas_service.users.infrastructure.persitence;

import org.springframework.stereotype.Component;

import io.github.roony11_1.tareas_service.users.core.application.registration.IUserRegistrationProvider;
import io.github.roony11_1.tareas_service.users.core.domain.models.GlobalRole;
import io.github.roony11_1.tareas_service.users.core.domain.models.User;
import io.github.roony11_1.tareas_service.users.core.domain.models.UserStatus;
import io.github.roony11_1.tareas_service.users.core.domain.repository.IUserRepository;

@Component
public class UserRegistrationProvider implements IUserRegistrationProvider
{
    private final IUserRepository userRepository;

    public UserRegistrationProvider(IUserRepository userRepository)
    {
        this.userRepository = userRepository;
    }

    @Override
    public User register(String username, String displayName, String email)
    {
        User user = User.register(username, displayName, email);

        return userRepository.save(user);
    }

    @Override
    public User registerAdmin(String username, String displayName, String email)
    {
        User admin = new User(
            username,
            displayName,
            email,
            GlobalRole.ADMIN,
            UserStatus.ACTIVE);

        return userRepository.save(admin);
    }
}
