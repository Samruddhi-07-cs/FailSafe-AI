package com.failsafeai.security;

import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.failsafeai.entity.UserEntity;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtTokenService {

    private final SecretKey signingKey;
    private final long expirationSeconds;

    public JwtTokenService(
            @Value("${failsafe.jwt.secret:}") String configuredSecret,
            @Value("${failsafe.jwt.expiration-seconds:3600}") long expirationSeconds) {
        if (expirationSeconds < 60 || expirationSeconds > 86_400) {
            throw new IllegalStateException("JWT expiration must be between 60 and 86400 seconds");
        }
        this.expirationSeconds = expirationSeconds;
        this.signingKey = configuredSecret == null || configuredSecret.isBlank()
                ? Keys.secretKeyFor(io.jsonwebtoken.SignatureAlgorithm.HS256)
                : decodeKey(configuredSecret);
    }

    public String issue(UserEntity user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(user.getEmail())
                .claim("role", user.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(expirationSeconds)))
                .signWith(signingKey)
                .compact();
    }

    public String subject(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claims.getSubject();
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }

    private SecretKey decodeKey(String configuredSecret) {
        try {
            return Keys.hmacShaKeyFor(Decoders.BASE64.decode(configuredSecret));
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("JWT_SECRET must be Base64 and decode to at least 32 bytes", exception);
        }
    }
}
