package io.github.roony11_1.tareas_service.auth.core.application.handlers;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import io.github.roony11_1.tareas_service.auth.core.application.exceptions.InvalidCredentialsException;
import io.github.roony11_1.tareas_service.auth.core.application.tokens.TokenIssuanceService;
import io.github.roony11_1.tareas_service.auth.core.domain.models.AuthenticationResult;
import io.github.roony11_1.tareas_service.auth.core.domain.models.Credentials;
import io.github.roony11_1.tareas_service.shared.application.IHandler;

@Service
public class AuthenticateHandler implements IHandler<Credentials, AuthenticationResult>
{
    private final AuthenticationManager authenticationManager;
    private final TokenIssuanceService tokenIssuanceService;

    public AuthenticateHandler(
        AuthenticationManager authenticationManager,
        TokenIssuanceService tokenIssuanceService)
    {
        this.authenticationManager = authenticationManager;
        this.tokenIssuanceService = tokenIssuanceService;
    }

    @Override
    public AuthenticationResult handle(Credentials credentials)
    {
        try
        {
            Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                    credentials.username(),
                    credentials.password()));

            return tokenIssuanceService.issueForPasswordAuthentication(authentication);
        }
        catch (AuthenticationException exception)
        {
            throw new InvalidCredentialsException();
        }
    }
}
