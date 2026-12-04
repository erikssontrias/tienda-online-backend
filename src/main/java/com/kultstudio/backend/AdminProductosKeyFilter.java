package com.kultstudio.backend;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Component
public class AdminProductosKeyFilter extends OncePerRequestFilter {

    @Value("${ADMIN_API_KEY:}")
    private String adminApiKey;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String method = request.getMethod();
        boolean escritura = "POST".equals(method) || "PUT".equals(method) || "DELETE".equals(method);
        return !escritura || !"/api/productos".equals(request.getServletPath())
                && !request.getServletPath().startsWith("/api/productos/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (adminApiKey == null || adminApiKey.isBlank()) {
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "Configura ADMIN_API_KEY en las variables de entorno del backend.");
            return;
        }

        String suppliedKey = request.getHeader("X-Admin-Key");
        if (suppliedKey == null || !MessageDigest.isEqual(
                adminApiKey.getBytes(StandardCharsets.UTF_8), suppliedKey.getBytes(StandardCharsets.UTF_8))) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Clave de administración no válida.");
            return;
        }
        chain.doFilter(request, response);
    }
}
