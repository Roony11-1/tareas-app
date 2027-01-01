package io.github.roony11_1.tareas_service.shared.security;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class SpringSecurityCurrentUser implements ICurrentUser
{
    @Override
    public UUID userId()
    {
        String subject = requireJwt().getSubject();

        try
        {
            return UUID.fromString(subject);
        }
        catch (IllegalArgumentException | NullPointerException exception)
        {
            throw new UnauthenticatedException("El token no contiene un userId valido");
        }
    }

    @Override
    public String username()
    {
        Jwt jwt = requireJwt();
        String username = jwt.getClaimAsString("username");

        if (username != null && !username.isBlank())
            return username;

        return jwt.getSubject();
    }

    @Override
    public String role()
    {
        String role = requireJwt().getClaimAsString("role");
        if (role != null && !role.isBlank())
            return role;

        return authorities().stream()
            .filter(authority -> authority.startsWith("ROLE_"))
            .map(authority -> authority.substring("ROLE_".length()))
            .findFirst()
            .orElse("UNKNOWN");
    }

    @Override
    public Set<String> authorities()
    {
        return requireAuthentication().getAuthorities()
            .stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    @Override
    public String accessToken()
    {
        return requireJwt().getTokenValue();
    }

    @Override
    public boolean hasRole(String role)
    {
        if (role == null || role.isBlank())
            return false;

        return authorities().contains("ROLE_" + role.toUpperCase());
    }

    @Override
    public boolean hasAnyRole(String... roles)
    {
        if (roles == null)
            return false;

        for (String role : roles)
        {
            if (hasRole(role))
                return true;
        }

        return false;
    }

    @Override
    public String auditComment(String prefix)
    {
        String role = role().toUpperCase();
        String username = username();
        String firstName = username == null || username.isBlank()
            ? "UNKNOWN"
            : username.trim().split("\\s+")[0].toUpperCase();

        return String.format("%s %s %s", prefix, role, firstName);
    }

    private static Authentication requireAuthentication()
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated())
            throw new UnauthenticatedException("No hay un usuario autenticado");

        return authentication;
    }

    private static Jwt requireJwt()
    {
        Authentication authentication = requireAuthentication();

        if (!(authentication.getPrincipal() instanceof Jwt jwt))
            throw new UnauthenticatedException("No hay un usuario autenticado con JWT");

        return jwt;
    }
}
