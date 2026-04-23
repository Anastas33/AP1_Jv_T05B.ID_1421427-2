package com.example.game.security;

import com.example.game.domain.model.Role;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class JwtProvider {

    private final SecretKey jwtSecret;
    private final long accessTokenValidity;
    private final long refreshTokenValidity;

    public JwtProvider(@Value("${jwt.secret}") String secret,
                       @Value("${jwt.access-token-validity}") long accessValidity,
                       @Value("${jwt.refresh-token-validity}") long refreshValidity) {
        this.jwtSecret = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenValidity = accessValidity;
        this.refreshTokenValidity = refreshValidity;
    }

    public String generateAccessToken(UUID userId, String login, Set<Role> roles) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + accessTokenValidity);

        List<String> rolesList = roles.stream().map(Role::name).collect(Collectors.toList());

        return Jwts.builder()
                .setSubject(userId.toString())
                .claim("login", login)
                .claim("roles", rolesList)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(jwtSecret)
                .compact();
    }

    public String generateRefreshToken(UUID userId) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + refreshTokenValidity);

        return Jwts.builder()
                .setSubject(userId.toString())
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(jwtSecret)
                .compact();
    }

    public boolean validateAccessToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(jwtSecret).build().parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean validateRefreshToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(jwtSecret).build().parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public Claims getClaims(String token) {
        return Jwts.parserBuilder().setSigningKey(jwtSecret).build().parseClaimsJws(token).getBody();
    }

    public UUID getUserIdFromToken(String token) {
        return UUID.fromString(getClaims(token).getSubject());
    }
}