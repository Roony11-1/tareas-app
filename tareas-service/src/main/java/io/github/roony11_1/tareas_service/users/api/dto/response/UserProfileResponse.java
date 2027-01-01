package io.github.roony11_1.tareas_service.users.api.dto.response;

import io.github.roony11_1.tareas_service.users.core.domain.models.UserProfile;

public record UserProfileResponse(
    String displayName,
    String email) 
{
    public static UserProfileResponse from(UserProfile profile)
    {
        return new UserProfileResponse(profile.getDisplayName(), profile.getEmail());
    }
}
