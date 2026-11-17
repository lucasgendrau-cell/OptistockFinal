package com.auth_service.security;

import com.auth_service.model.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

/**
 * Emission et lecture des JWT (HS256, cle symetrique partagee).
 * <p>
 * Le meme secret devra etre connu du gateway (et plus tard des autres
 * microservices) pour valider les tokens emis ici. Pour l'instant il est
 * duplique dans application.yaml de auth-service et gateway ; a terme il
 * doit etre centralise dans le repo OptiStockConfig servi par config-server.
 */
@Component
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationMillis;

    public JwtService(
            @Value("${optistock.jwt.secret}") String base64Secret,
            @Value("${optistock.jwt.expiration-minutes:60}") long expirationMinutes) {
        this.signingKey = Keys.hmacShaKeyFor(Base64.getDecoder().decode(base64Secret));
        this.expirationMillis = expirationMinutes * 60_000L;
    }

    public String generateToken(String username, Role role, Long supplierId) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMillis);
        io.jsonwebtoken.JwtBuilder builder = Jwts.builder()
                .subject(username)
                .claim("role", role.name())
                .issuedAt(now)
                .expiration(expiry);
        if (supplierId != null) {
            builder.claim("supplierId", supplierId);
        }
        return builder.signWith(signingKey, Jwts.SIG.HS256).compact();
    }

    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    public String extractRole(String token) {
        return parseClaims(token).get("role", String.class);
    }

    public boolean isTokenValid(String token, String expectedUsername) {
        Claims claims = parseClaims(token);
        return claims.getSubject().equals(expectedUsername) && claims.getExpiration().after(new Date());
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
