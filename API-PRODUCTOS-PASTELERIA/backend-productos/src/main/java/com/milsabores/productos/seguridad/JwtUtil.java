package com.milsabores.productos.seguridad;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;

@Component
public class JwtUtil {

    // ⚠️ IMPORTANTE: Esta clave debe ser IGUAL a la que usas en el microservicio de Usuarios.
    // Si allá usaste una clave diferente, pégala aquí.
    private static final String SECRET_KEY = "my-super-strong-jwt-secret-key-1234567890";

    private Key getSigningKey() {
        // Asegúrate de usar StandardCharsets.UTF_8 para evitar problemas de codificación
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
    }

    public Claims extractAllClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            // Token inválido, expirado o manipulado
            return null;
        }
    }
}