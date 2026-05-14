package com.smartrecrute.system.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    // ─── Public API ──────────────────────────────────────────────────────────

    /**
     * Generate a JWT token for the given UserDetails.
     */
    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    /**
     * Generate a JWT token with extra claims.
     */
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return Jwts.builder()
                .claims(extraClaims)                                          // 0.12.x API
                .subject(userDetails.getUsername())                           // 0.12.x API
                .issuedAt(new Date(System.currentTimeMillis()))               // 0.12.x API
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration)) // 0.12.x API
                .signWith(getSigningKey())                                    // key type inferred
                .compact();
    }

    /**
     * Check whether a token is valid for the given UserDetails.
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    /**
     * Extract the username (subject) from a token.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // ─── Private helpers ─────────────────────────────────────────────────────

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()                      // ✅ 0.12.x: parser() not parserBuilder()
                .verifyWith(getSigningKey())       // ✅ 0.12.x: verifyWith() not setSigningKey()
                .build()
                .parseSignedClaims(token)          // ✅ 0.12.x: parseSignedClaims() not parseClaimsJws()
                .getPayload();                     // ✅ 0.12.x: getPayload() not getBody()
    }

    private SecretKey getSigningKey() {
        // Derive a consistent byte array from the secret string
        byte[] keyBytes = secretKey.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);       // ✅ returns SecretKey (not Key) for 0.12.x
    }
}

