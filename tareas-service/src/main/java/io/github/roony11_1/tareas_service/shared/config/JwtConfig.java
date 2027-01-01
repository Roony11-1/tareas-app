package io.github.roony11_1.tareas_service.shared.config;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;

import java.util.Base64;

@Configuration
public class JwtConfig
{
    @Bean
    public JwtEncoder jwtEncoder(@Value("${app.auth.token.secret}") String secret)
    {
        SecretKey secretKey = buildSecretKey(secret);

        return new NimbusJwtEncoder(new ImmutableSecret<>(secretKey));
    }

    @Bean
    public JwtDecoder jwtDecoder(
        @Value("${app.auth.token.secret}") String secret,
        @Value("${app.auth.token.issuer:http://localhost:8080}") String issuer,
        ObjectProvider<OAuth2AuthorizationService> authorizationServiceProvider)
    {
        SecretKey secretKey = buildSecretKey(secret);

        NimbusJwtDecoder decoder = NimbusJwtDecoder
            .withSecretKey(secretKey)
            .macAlgorithm(MacAlgorithm.HS256)
            .build();

        OAuth2TokenValidator<Jwt> issuerValidator = JwtValidators.createDefaultWithIssuer(issuer);
        OAuth2TokenValidator<Jwt> revocationValidator = new AuthorizationRevocationValidator(authorizationServiceProvider);

        decoder.setJwtValidator(new org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator<>(
            issuerValidator,
            revocationValidator));

        return decoder;
    }

    private static SecretKey buildSecretKey(String secret)
    {
        byte[] keyBytes = Base64.getDecoder().decode(secret);

        if (keyBytes.length < 32)
            throw new IllegalArgumentException("JWT secret must contain at least 32 bytes");

        return new SecretKeySpec(keyBytes, "HmacSHA256");
    }

    private static final class AuthorizationRevocationValidator implements OAuth2TokenValidator<Jwt>
    {
        private final ObjectProvider<OAuth2AuthorizationService> authorizationServiceProvider;

        private AuthorizationRevocationValidator(ObjectProvider<OAuth2AuthorizationService> authorizationServiceProvider)
        {
            this.authorizationServiceProvider = authorizationServiceProvider;
        }

        @Override
        public OAuth2TokenValidatorResult validate(Jwt jwt)
        {
            String tokenValue = jwt.getTokenValue();
            if (tokenValue == null || tokenValue.isBlank())
                return invalidToken();

            OAuth2AuthorizationService authorizationService = authorizationServiceProvider.getIfAvailable();
            if (authorizationService == null)
                return invalidToken();

            OAuth2Authorization authorization = authorizationService.findByToken(
                tokenValue,
                OAuth2TokenType.ACCESS_TOKEN);

            if (authorization == null)
                return invalidToken();

            OAuth2Authorization.Token<OAuth2AccessToken> accessToken = authorization.getAccessToken();
            if (accessToken == null || !accessToken.isActive())
                return invalidToken();

            return OAuth2TokenValidatorResult.success();
        }

        private static OAuth2TokenValidatorResult invalidToken()
        {
            return OAuth2TokenValidatorResult.failure(
                new OAuth2Error("invalid_token", "The access token is invalid, expired or revoked", null));
        }
    }
}
