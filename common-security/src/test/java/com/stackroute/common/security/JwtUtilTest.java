package com.stackroute.common.security;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class JwtUtilTest {
    private static final String SECRET = "unit-test-secret-unit-test-secret-1234";

    @Test
    void roundTripReturnsSubject() {
        JwtUtil jwt = new JwtUtil(SECRET, 60_000);
        assertEquals("a@b.com", jwt.subjectOrNull(jwt.generate("a@b.com")));
    }

    @Test
    void tamperedTokenRejected() {
        JwtUtil jwt = new JwtUtil(SECRET, 60_000);
        String t = jwt.generate("a@b.com");
        assertNull(jwt.subjectOrNull(t.substring(0, t.length() - 2) + "xx"));
    }

    @Test
    void tokenFromOtherSecretRejected() {
        String t = new JwtUtil("another-secret-another-secret-123456", 60_000).generate("a@b.com");
        assertNull(new JwtUtil(SECRET, 60_000).subjectOrNull(t));
    }

    @Test
    void expiredTokenRejected() {
        JwtUtil jwt = new JwtUtil(SECRET, -1000);
        assertNull(jwt.subjectOrNull(jwt.generate("a@b.com")));
    }

    @Test
    void shortSecretRefused() {
        assertThrows(IllegalArgumentException.class, () -> new JwtUtil("short", 1000));
    }

    @Test
    void bearerParsing() {
        assertEquals("abc", JwtUtil.bearer("Bearer abc"));
        assertNull(JwtUtil.bearer("Basic abc"));
        assertNull(JwtUtil.bearer(null));
    }
}
