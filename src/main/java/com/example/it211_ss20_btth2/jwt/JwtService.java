package com.example.it211_ss20_btth2.jwt;

import com.example.it211_ss20_btth2.entity.Account;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {

    private final String secret =
            "my-super-secret-key-for-ss20-artwork-gallery-256-bit";

    private final SecretKey key =
            Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

    private final long accessExpiration =
            1000L * 60 * 15;

    private final long refreshExpiration =
            1000L * 60 * 60 * 24 * 7;

    public String generateAccessToken(Account account) {

        List<String> roles = account.getRoles()
                .stream()
                .map(role -> role.getRoleName())
                .toList();

        return generateToken(
                account.getUsername(),
                roles,
                accessExpiration
        );
    }

    public String generateRefreshToken(Account account) {

        List<String> roles = account.getRoles()
                .stream()
                .map(role -> role.getRoleName())
                .toList();

        return generateToken(
                account.getUsername(),
                roles,
                refreshExpiration
        );
    }

    private String generateToken(
            String username,
            List<String> roles,
            long expirationTime
    ) {
        Date now = new Date();
        Date expiration =
                new Date(now.getTime() + expirationTime);

        return Jwts.builder()
                .subject(username)
                .claim("roles", roles)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(key)
                .compact();
    }

    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }

    public boolean isTokenValid(String token) {
        try {
            extractClaims(token);

            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}