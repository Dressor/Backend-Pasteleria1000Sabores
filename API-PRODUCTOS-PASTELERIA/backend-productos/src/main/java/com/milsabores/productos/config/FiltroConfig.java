package com.milsabores.productos.config;

import com.milsabores.productos.seguridad.JwtFiltro;
import com.milsabores.productos.seguridad.JwtUtil;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FiltroConfig {

    // Spring inyecta automáticamente el @Component JwtUtil aquí
    private final JwtUtil jwtUtil;

    public FiltroConfig(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Bean
    public FilterRegistrationBean<JwtFiltro> jwtFilter() {
        FilterRegistrationBean<JwtFiltro> fr = new FilterRegistrationBean<>();

        // Creamos el filtro manualmente pasándole el JwtUtil
        fr.setFilter(new JwtFiltro(jwtUtil));

        // Aplicar a todas las rutas de la API v1
        fr.addUrlPatterns("/api/v1/*");

        // Orden bajo para que se ejecute antes
        fr.setOrder(1);

        return fr;
    }
}