package io.github.roony11_1.tareas_service.users.core.application.handlers;

import org.springframework.stereotype.Service;

import io.github.roony11_1.tareas_service.shared.application.exceptions.NotFound;
import io.github.roony11_1.tareas_service.shared.security.ICurrentUser;
import io.github.roony11_1.tareas_service.users.core.domain.models.User;
import io.github.roony11_1.tareas_service.users.core.domain.repository.IUserRepository;

@Service
public class GetProfileHandler
{
    private final ICurrentUser currentUser;
    private final IUserRepository userRepository;

    public GetProfileHandler(ICurrentUser currentUser, IUserRepository userRepository)
    {
        this.currentUser = currentUser;
        this.userRepository = userRepository;
    }

    public User getProfile() 
    {
        var id = currentUser.userId();

        return userRepository.findById(id)
            .orElseThrow(() -> new NotFound());
    }
}