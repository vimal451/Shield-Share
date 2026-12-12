package com.stackroute.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/** Issues and validates HS256 JWTs. Every service shares the same secret ({@code jwt.secret}). */
public class JwtUtil {

    private final SecretKey key;
    private final long ttlMillis;

    public JwtUtil(String secret, long ttlMillis) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("jwt.secret must be at least 32 bytes long");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.ttlMillis = ttlMillis;
    }

    public String generate(String subject) {
        Date now = new Date();
        return Jwts.builder()
                .subject(subject)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + ttlMillis))
                .signWith(key)
                .compact();
    }

    /** @throws JwtException if the token is malformed, expired or has a bad signature */
    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    /** @return the token subject, or {@code null} if the token is invalid */
    public String subjectOrNull(String token) {
        try {
            return parse(token).getSubject();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    /** Extracts the token from an {@code Authorization: Bearer ...} header value, or null. */
    public static String bearer(String header) {
        return header != null && header.startsWith("Bearer ") && header.length() > 7 ? header.substring(7) : null;
    }
}
