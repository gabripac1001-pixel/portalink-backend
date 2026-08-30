package com.portalink.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Crea y valida los tokens JWT. El token guarda el codigo del usuario (subject)
 * y su rol, y se firma con una clave secreta definida en application.properties.
 */
@Service
public class JwtService {

    private final SecretKey clave;
    private final long expiracionMs;

    public JwtService(
            @Value("${portalink.jwt.secret}") String secret,
            @Value("${portalink.jwt.expiration-ms}") long expiracionMs) {
        this.clave = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiracionMs = expiracionMs;
    }

    public String generarToken(String codigo, String rol) {
        Date ahora = new Date();
        Date vence = new Date(ahora.getTime() + expiracionMs);
        return Jwts.builder()
                .subject(codigo)
                .claim("rol", rol)
                .issuedAt(ahora)
                .expiration(vence)
                .signWith(clave)
                .compact();
    }

    /** Devuelve el codigo del usuario si el token es valido; null si no lo es. */
    public String codigoSiEsValido(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(clave)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return claims.getSubject();
        } catch (Exception ex) {
            return null;
        }
    }
}
