package com.taskflow.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    @Test
    void rejectsMissingJwtSecret() {
        assertThrows(IllegalArgumentException.class, () -> new JwtService("", 60_000));
    }

    @Test
    void rejectsJwtSecretShorterThan32Bytes() {
        assertThrows(IllegalArgumentException.class, () -> new JwtService("too-short", 60_000));
    }

    @Test
    void generatesAndValidatesTokenWithConfiguredSecret() {
        String email = "student@example.com";
        JwtService jwtService = new JwtService("0123456789abcdef0123456789abcdef", 60_000);
        UserDetails user = User.withUsername(email)
                .password("encoded-password")
                .roles("USER")
                .build();

        String token = jwtService.generateToken(email, 1L);

        assertEquals(email, jwtService.extractEmail(token));
        assertTrue(jwtService.isTokenValid(token, user));
    }
}
