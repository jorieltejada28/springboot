package com.example.demo.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;

public class JwtFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            sendJsonError(response, HttpServletResponse.SC_UNAUTHORIZED, "Missing or invalid Authorization header", request.getRequestURI());
            return;
        }

        String token = authHeader.substring(7);
        try {
            String subject = JwtUtil.validateToken(token);
            request.setAttribute("user", subject);
        } catch (Exception e) {
            sendJsonError(response, HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired token", request.getRequestURI());
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void sendJsonError(@NonNull HttpServletResponse response, int status, @NonNull String message, @NonNull String path) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        String json = String.format(
                "{\"timestamp\": \"%s\", \"status\": %d, \"error\": \"%s\", \"path\": \"%s\"}",
                Instant.now().toString(),
                status,
                message,
                path
        );
        response.getWriter().write(json);
    }
}
