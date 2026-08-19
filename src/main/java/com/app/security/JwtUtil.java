package com.app.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/*Generates and validates the app's JWTs: signs a token with the app's secret
  key, embeds the username as the subject, and checks expiry on incoming tokens.*/

@Component
public class JwtUtil {

    private final String SECRET_STRING = "CookieMonstersSuperSecretKeyMustBeVeryLong2026";
    private final SecretKey key = Keys.hmacShaKeyFor(SECRET_STRING.getBytes());

    // token validity: 24 hours idk i think it should change
    private final long EXPIRATION_TIME = 86400000L;

    public String generateToken(String username) {
        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(key)
                .compact();
    }

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    public boolean isTokenValid(String token) {
        try {
            return !extractAllClaims(token).getExpiration().before(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}