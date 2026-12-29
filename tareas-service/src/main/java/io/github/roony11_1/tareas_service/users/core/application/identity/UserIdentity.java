package io.github.roony11_1.tareas_service.users.core.application.identity;

import io.github.roony11_1.tareas_service.users.core.domain.models.UserStatus;

import java.util.UUID;

public record UserIdentity(
    UUID id,
    UserStatus status)
{
    public boolean isActive()
    {
        return status == UserStatus.ACTIVE;
    }
}