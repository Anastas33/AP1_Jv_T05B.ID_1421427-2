package com.example.game.security;

import com.example.game.domain.model.Role;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class JwtUtil {

    public JwtAuthentication createAuthentication(Claims claims) {
        UUID userId = UUID.fromString(claims.getSubject());
        @SuppressWarnings("unchecked")
        java.util.List<String> rolesList = claims.get("roles", java.util.List.class);
        Set<Role> roles = rolesList.stream()
                .map(Role::valueOf)
                .collect(Collectors.toSet());

        return new JwtAuthentication(userId, roles, true);
    }
}