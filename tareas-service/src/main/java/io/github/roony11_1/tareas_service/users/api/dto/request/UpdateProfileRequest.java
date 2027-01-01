package io.github.roony11_1.tareas_service.users.api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
    @Size(min = 2, max = 100)
    String displayName,

    @Email
    @Size(max = 255)
    String email)
{
    public boolean hasDisplayName()
    {
        return displayName != null && !displayName.isBlank();
    }

    public boolean hasEmail()
    {
        return email != null && !email.isBlank();
    }

    public boolean isEmpty()
    {
        return !hasDisplayName() && !hasEmail();
    }
}