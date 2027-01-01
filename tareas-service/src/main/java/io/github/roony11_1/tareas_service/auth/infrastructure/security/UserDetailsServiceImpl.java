package io.github.roony11_1.tareas_service.auth.infrastructure.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import io.github.roony11_1.tareas_service.auth.core.domain.models.StoredCredentials;
import io.github.roony11_1.tareas_service.auth.core.domain.repository.IStoredCredentialsRepository;
import io.github.roony11_1.tareas_service.users.core.domain.models.User;
import io.github.roony11_1.tareas_service.users.core.domain.repository.IUserRepository;

@Service
public class UserDetailsServiceImpl implements UserDetailsService
{
    private final IUserRepository userRepository;
    private final IStoredCredentialsRepository credentialsRepository;

    public UserDetailsServiceImpl(
        IUserRepository userRepository,
        IStoredCredentialsRepository credentialsRepository)
    {
        this.userRepository = userRepository;
        this.credentialsRepository = credentialsRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
    {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        StoredCredentials credentials = credentialsRepository.findById(user.getId())
            .orElseThrow(() -> new UsernameNotFoundException("Credentials not found for user: " + username));

        return org.springframework.security.core.userdetails.User
            .withUsername(user.getUsername())
            .password(credentials.getPasswordHash())
            .authorities("ROLE_" + user.getRole().name())
            .disabled(!user.isActive())
            .build();
    }
}
