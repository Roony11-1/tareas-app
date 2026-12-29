package io.github.roony11_1.tareas_service.auth.core.application.tokens;

import java.util.UUID;

public interface ITokenProvider 
{
    IssuedTokens issue(UUID userId);
}
