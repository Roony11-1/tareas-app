package io.github.roony11_1.tareas_service.auth.infrastructure.security;

import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientAuthenticationToken;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.util.StringUtils;

/**
 * Permite a un cliente p�blico (ClientAuthenticationMethod.NONE) usar el
 * endpoint est�ndar /oauth2/token con grant_type=refresh_token enviando solo
 * client_id, sin proof key PKCE (el flujo password/refresh no es authorization_code).
 */
public class PublicRefreshTokenClientAuthenticationConverter implements AuthenticationConverter
{
    @Override
    public Authentication convert(HttpServletRequest request)
    {
        if (!"POST".equals(request.getMethod()))
            return null;

        String grantType = request.getParameter("grant_type");
        if (!AuthorizationGrantType.REFRESH_TOKEN.getValue().equals(grantType))
            return null;

        if (StringUtils.hasText(request.getHeader(HttpHeaders.AUTHORIZATION)))
            return null;

        if (StringUtils.hasText(request.getParameter("client_secret")))
            return null;

        String[] clientIds = request.getParameterValues("client_id");
        if (clientIds == null || clientIds.length == 0)
            return null;

        if (clientIds.length != 1 || !StringUtils.hasText(clientIds[0]))
        {
            throw new OAuth2AuthenticationException(
                new OAuth2Error("invalid_request", "client_id must be provided exactly once", null));
        }

        String clientId = clientIds[0];
        Map<String, Object> additionalParameters = new HashMap<>();
        request.getParameterMap().forEach((name, values) -> 
        {
            if ("client_id".equals(name))
                return;

            additionalParameters.put(name, values.length == 1 ? values[0] : values);
        });

        return new OAuth2ClientAuthenticationToken(
            clientId,
            ClientAuthenticationMethod.NONE,
            null,
            additionalParameters);
    }
}
