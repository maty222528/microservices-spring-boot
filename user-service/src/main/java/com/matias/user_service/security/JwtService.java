
package com.matias.user_service.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import java.util.List;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expiration;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expiration) {

        byte[] keyBytes = Decoders.BASE64.decode(secret);

        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.expiration = expiration;
    }

    // Genera un JWT para el usuario indicado
    public String generateToken(CustomUserDetails userDetails) {

        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
            .subject(userDetails.getUsername())
            .claim("userId", userDetails.getId())
            .claim("roles", List.of(userDetails.getRole()))
            .issuedAt(now)
            .expiration(expirationDate)
            .signWith(signingKey)
            .compact();
    }

    // Extrae el username del token
    public String extractUsername(String token) {

        return extractAllClaims(token).getSubject();
    }

    // Comprueba que el token pertenezca al usuario
    // y que todavía no haya expirado
    public boolean isTokenValid(String token, String username) {

        String tokenUsername = extractUsername(token);

        return tokenUsername.equals(username)
                && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {

        Date expirationDate = extractAllClaims(token).getExpiration();

        return expirationDate.before(new Date());
    }

    // Lee y verifica la firma del JWT
    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
