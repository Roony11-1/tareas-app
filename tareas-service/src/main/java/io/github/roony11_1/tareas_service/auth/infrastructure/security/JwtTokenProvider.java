package io.github.roony11_1.tareas_service.auth.infrastructure.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Component;

import io.github.roony11_1.tareas_service.auth.core.application.tokens.IssuedTokens;
import io.github.roony11_1.tareas_service.auth.core.application.tokens.ITokenProvider;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Component
public class JwtTokenProvider implements ITokenProvider
{
    private final JwtEncoder jwtEncoder;
    private final String issuer;
    private final Duration accessTokenTtl;
    private final Duration refreshTokenTtl;

    private final SecureRandom secureRandom = new SecureRandom();

    public JwtTokenProvider(
        JwtEncoder jwtEncoder,
        @Value("${app.auth.token.issuer}") String issuer,
        @Value("${app.auth.token.access-token-ttl}") Duration accessTokenTtl,
        @Value("${app.auth.token.refresh-token-ttl}") Duration refreshTokenTtl)
    {
        this.jwtEncoder = jwtEncoder;
        this.issuer = issuer;
        this.accessTokenTtl = accessTokenTtl;
        this.refreshTokenTtl = refreshTokenTtl;
    }

    @Override
    public IssuedTokens issue(UUID userId)
    {
        Instant now = Instant.now();

        Instant accessTokenExpiresAt = now.plus(accessTokenTtl);
        Instant refreshTokenExpiresAt = now.plus(refreshTokenTtl);

        String accessToken = createAccessToken(
            userId,
            now,
            accessTokenExpiresAt);

        String refreshToken = createRefreshToken();

        String refreshTokenHash = hashRefreshToken(refreshToken);

        return new IssuedTokens(
            accessToken,
            refreshToken,
            refreshTokenHash,
            accessTokenExpiresAt,
            refreshTokenExpiresAt
        );
    }

    private String createAccessToken(
        UUID userId,
        Instant issuedAt,
        Instant expiresAt)
    {
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer(issuer)
            .subject(userId.toString())
            .issuedAt(issuedAt)
            .expiresAt(expiresAt)
            .build();

        JwsHeader header = JwsHeader
            .with(MacAlgorithm.HS256)
            .build();

        return jwtEncoder
            .encode(JwtEncoderParameters.from(header, claims))
            .getTokenValue();
    }

    private String createRefreshToken()
    {
        byte[] bytes = new byte[64];

        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes);
    }

    private String hashRefreshToken(String refreshToken)
    {
        try
        {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(refreshToken.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder().encodeToString(hash);
        }
        catch (Exception exception)
        {
            throw new IllegalStateException("Unable to hash refresh token", exception);
        }
    }
}