
package com.virtutrade.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final SecretKey key = Keys.hmacShaKeyFor(
        System.getenv("VIRTUTRADE_JWT_SECRET")
            .getBytes(StandardCharsets.UTF_8)
    );

    private static final long EXPIRATION_TIME =
            1000L * 60 * 60 * 24;

    public String generateToken(String email) {
        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date())
                .expiration(new Date(
                    System.currentTimeMillis() + EXPIRATION_TIME
                ))
                .signWith(key)
                .compact();
    }

    public String extractEmail(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
}
