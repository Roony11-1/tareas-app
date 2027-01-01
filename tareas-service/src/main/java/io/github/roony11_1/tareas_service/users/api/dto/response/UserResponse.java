package io.github.roony11_1.tareas_service.users.api.dto.response;

import java.time.Instant;

import io.github.roony11_1.tareas_service.users.core.domain.models.User;

public record UserResponse(
    String id,
    String username,
    String status,
    String rol,
    UserProfileResponse profile,
    Instant createdAt) 
{
    public static UserResponse from(User user)
    {
        return new UserResponse(
            user.getId().toString(),
            user.getUsername(),
            user.getStatus().name(),
            user.getRole().name(),
            UserProfileResponse.from(user.getProfile()),
            user.getCreatedAt()
        );
    }
}
