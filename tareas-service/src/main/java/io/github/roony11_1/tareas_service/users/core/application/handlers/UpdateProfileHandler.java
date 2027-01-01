package io.github.roony11_1.tareas_service.users.core.application.handlers;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.roony11_1.tareas_service.shared.application.exceptions.NotFound;
import io.github.roony11_1.tareas_service.shared.security.ICurrentUser;
import io.github.roony11_1.tareas_service.users.api.dto.request.UpdateProfileRequest;
import io.github.roony11_1.tareas_service.users.core.domain.models.User;
import io.github.roony11_1.tareas_service.users.core.domain.repository.IUserRepository;

@Service
public class UpdateProfileHandler 
{
    private final ICurrentUser currentUser;
    private final IUserRepository userRepository;

    public UpdateProfileHandler(ICurrentUser currentUser, IUserRepository userRepository)
    {
        this.currentUser = currentUser;
        this.userRepository = userRepository;
    }

    @Transactional
    public User updateProfile(UpdateProfileRequest request)
    {
        if (request.isEmpty())
            throw new IllegalArgumentException("At least one field is required");

        var id = currentUser.userId();

        var user = userRepository.findById(id)
            .orElseThrow(() -> new NotFound());

        user.getProfile().update(
            request.hasDisplayName() ? request.displayName() : null,
            request.hasEmail() ? request.email() : null);

        return user;
    }
}
