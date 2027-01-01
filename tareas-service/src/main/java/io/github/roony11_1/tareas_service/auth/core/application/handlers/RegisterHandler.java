package io.github.roony11_1.tareas_service.auth.core.application.handlers;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.roony11_1.tareas_service.auth.core.application.crypto.PasswordHasher;
import io.github.roony11_1.tareas_service.auth.core.application.exceptions.UsernameAlreadyExistsException;
import io.github.roony11_1.tareas_service.auth.core.domain.models.RegisterUserCommand;
import io.github.roony11_1.tareas_service.auth.core.domain.models.StoredCredentials;
import io.github.roony11_1.tareas_service.auth.core.domain.repository.IStoredCredentialsRepository;
import io.github.roony11_1.tareas_service.shared.application.IHandler;
import io.github.roony11_1.tareas_service.users.core.application.identity.IUserIdentityProvider;
import io.github.roony11_1.tareas_service.users.core.application.registration.IUserRegistrationProvider;
import io.github.roony11_1.tareas_service.users.core.domain.models.User;

@Service
public class RegisterHandler implements IHandler<RegisterUserCommand, User>
{
    private final IUserIdentityProvider userIdentityProvider;
    private final IUserRegistrationProvider userRegistrationProvider;
    private final IStoredCredentialsRepository credentialsRepository;
    private final PasswordHasher passwordHasher;

    public RegisterHandler(
        IUserIdentityProvider userIdentityProvider,
        IUserRegistrationProvider userRegistrationProvider,
        IStoredCredentialsRepository credentialsRepository,
        PasswordHasher passwordHasher)
    {
        this.userIdentityProvider = userIdentityProvider;
        this.userRegistrationProvider = userRegistrationProvider;
        this.credentialsRepository = credentialsRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    @Transactional
    public User handle(RegisterUserCommand command)
    {
        if (userIdentityProvider.existsByUsername(command.username()))
            throw new UsernameAlreadyExistsException(command.username());

        User user = userRegistrationProvider.register(
            command.username(),
            command.displayName(),
            command.email());
        
        StoredCredentials credentials = new StoredCredentials(
            user.getId(),
            passwordHasher.hash(command.password()));

        credentialsRepository.save(credentials);

        return user;
    }
}
