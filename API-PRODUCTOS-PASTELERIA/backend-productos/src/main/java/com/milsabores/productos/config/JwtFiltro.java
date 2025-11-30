package com.milsabores.productos.seguridad;

import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

// NOTA: No le ponemos @Component aquí para evitar que Spring lo registre duplicado 
// (ya lo registramos manualmente en FiltroConfig).
public class JwtFiltro implements Filter {

    private final JwtUtil jwtUtil;

    public JwtFiltro(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        // 1. IMPORTANTE PARA REACT: Permitir preflight requests (OPTIONS)
        // Sin esto, CORS fallará aunque tengas CorsConfig.
        if (req.getMethod().equalsIgnoreCase("OPTIONS")) {
            chain.doFilter(request, response);
            return;
        }

        // 2. Permitir GET públicos sin token
        if (req.getMethod().equalsIgnoreCase("GET") && req.getHeader("Authorization") == null) {
            chain.doFilter(request, response);
            return;
        }

        // 3. Validar Token para POST, PUT, DELETE (o GET con token)
        String authHeader = req.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            Claims claims = jwtUtil.extractAllClaims(token);

            if (claims != null) {
                // Guardamos los claims en el request para que el Controlador los lea
                req.setAttribute("claims", claims);
            }
        }

        // Continuar con la cadena (El controlador decidirá si rechaza si claims es null)
        chain.doFilter(request, response);
    }
}