package io.github.roony11_1.tareas_service.users.core.application.registration;

import io.github.roony11_1.tareas_service.users.core.domain.models.User;

public interface IUserRegistrationProvider
{
    User register(String username, String displayName, String email);

    User registerAdmin(String username, String displayName, String email);
}
