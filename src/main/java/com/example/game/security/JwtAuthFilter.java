package com.example.game.security;

import com.example.game.domain.service.AuthService; // Или тот сервис, который вы используете
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component; // <--- ВАЖНО: Эта аннотация делает класс видимым для Spring
import org.springframework.web.filter.GenericFilterBean;

import java.io.IOException;

@Component
public class JwtAuthFilter extends GenericFilterBean {

    private final AuthService authService;
    private final JwtProvider jwtProvider;
    private final JwtUtil jwtUtil;

    public JwtAuthFilter(AuthService authService, JwtProvider jwtProvider, JwtUtil jwtUtil) {
        this.authService = authService;
        this.jwtProvider = jwtProvider;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String uri = httpRequest.getRequestURI();

        System.out.println(">>> Filter processing: " + uri);

        if (uri.equals("/auth/login") || uri.equals("/auth/register") ||
                uri.equals("/auth/refresh/access") ||
                uri.equals("/auth/refresh/refresh")) {
            chain.doFilter(request, response);
            return;
        }

        String authHeader = httpRequest.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println(">>> No token or invalid format");
            httpResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing or invalid Authorization header");
            return;
        }

        String token = authHeader.substring(7);

        try {
            if (!jwtProvider.validateAccessToken(token)) {
                httpResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
                return;
            }

            Claims claims = jwtProvider.getClaims(token);
            JwtAuthentication authentication = jwtUtil.createAuthentication(claims);

            SecurityContextHolder.getContext().setAuthentication(authentication);
            System.out.println(">>> Authentication set for user: " + authentication.getPrincipal());

            chain.doFilter(request, response);
        } catch (Exception e) {
            httpResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authentication error: " + e.getMessage());
        }
    }
}