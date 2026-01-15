package com.ecoapp.backend.util;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    private final String secretKey;
    private final long validityMs;

    // Default constructor for Spring injection
    public JwtUtil() {
        this.secretKey = "ecoappSecret123haye2te32uyt1f2wghsavgwqegeyjkkwjehgfhgjhedkj";
        this.validityMs = 24 * 60 * 60 * 1000; // 24h
    }

    // Constructor for tests
    public JwtUtil(String secretKey, long validityMs) {
        this.secretKey = secretKey;
        this.validityMs = validityMs;
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    // Generate JWT token
    public String generateToken(Integer userId, String role) {
        return Jwts.builder()
                .claim("userId", userId)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + validityMs))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // Validate token and get claims
    public Claims validateToken(String token) throws JwtException {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // Extract userId from token
    public Integer getUserIdFromToken(String token) {
        Object id = validateToken(token).get("userId");
        if (id instanceof Integer integer) return integer;
        if (id instanceof Number number) return number.intValue();
        throw new JwtException("Invalid userId in token");
    }
}
