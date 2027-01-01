package io.github.roony11_1.tareas_service.auth.infrastructure.bootstrap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import io.github.roony11_1.tareas_service.auth.core.application.crypto.PasswordHasher;
import io.github.roony11_1.tareas_service.auth.core.domain.models.StoredCredentials;
import io.github.roony11_1.tareas_service.auth.core.domain.repository.IStoredCredentialsRepository;
import io.github.roony11_1.tareas_service.users.core.application.identity.IUserIdentityProvider;
import io.github.roony11_1.tareas_service.users.core.application.registration.IUserRegistrationProvider;
import io.github.roony11_1.tareas_service.users.core.domain.models.User;

@Component
public class AdminBootstrapRunner implements ApplicationRunner
{
    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);

    private final IUserIdentityProvider userIdentityProvider;
    private final IUserRegistrationProvider userRegistrationProvider;
    private final IStoredCredentialsRepository credentialsRepository;
    private final PasswordHasher passwordHasher;
    private final String adminUsername;
    private final String adminPassword;

    public AdminBootstrapRunner(
        IUserIdentityProvider userIdentityProvider,
        IUserRegistrationProvider userRegistrationProvider,
        IStoredCredentialsRepository credentialsRepository,
        PasswordHasher passwordHasher,
        @Value("${app.auth.admin.username:admin}") String adminUsername,
        @Value("${app.auth.admin.password:admin}") String adminPassword)
    {
        this.userIdentityProvider = userIdentityProvider;
        this.userRegistrationProvider = userRegistrationProvider;
        this.credentialsRepository = credentialsRepository;
        this.passwordHasher = passwordHasher;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args)
    {
        if (userIdentityProvider.hasAdmin())
            return;

        if (userIdentityProvider.existsByUsername(adminUsername))
        {
            log.warn("No se crea el administrador inicial: el usuario '{}' ya existe con rol no ADMIN", adminUsername);
            return;
        }

        User admin = userRegistrationProvider.registerAdmin(adminUsername, adminUsername, null);

        credentialsRepository.save(new StoredCredentials(admin.getId(), passwordHasher.hash(adminPassword)));

        log.info("Usuario administrador inicial '{}' creado", adminUsername);
    }
}
