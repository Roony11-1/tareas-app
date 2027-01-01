package io.github.roony11_1.tareas_service.shared.security;

import java.util.Set;
import java.util.UUID;

public interface ICurrentUser
{
    UUID userId();

    String username();

    String role();

    Set<String> authorities();

    String accessToken();

    boolean hasRole(String role);

    boolean hasAnyRole(String... roles);

    String auditComment(String prefix);
}
