package com.example.game.domain.service;

import com.example.game.security.JwtAuthentication;
import com.example.game.security.JwtProvider;
import com.example.game.security.JwtUtil;
import com.example.game.domain.model.User;
import com.example.game.web.model.JwtRequest;
import com.example.game.web.model.JwtResponse;
import com.example.game.web.model.SignUpRequest;
import io.jsonwebtoken.Claims;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class AuthService {
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final JwtUtil jwtUtil;

    public AuthService(UserService userService,
                       PasswordEncoder passwordEncoder,
                       JwtProvider jwtProvider,
                       JwtUtil jwtUtil) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
        this.jwtUtil = jwtUtil;
    }

    public JwtResponse login(JwtRequest request) {
        User user = userService.findByLogin(request.getLogin())
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid password");
        }

        String accessToken = jwtProvider.generateAccessToken(user.getId(), user.getLogin(), user.getRoles());
        String refreshToken = jwtProvider.generateRefreshToken(user.getId());

        JwtAuthentication authentication = jwtUtil.createAuthentication(
                jwtProvider.getClaims(accessToken)
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        return new JwtResponse(accessToken, refreshToken, user.getId(), user.getLogin(), user.getRoles());
    }

    public JwtResponse refreshAccessToken(String refreshToken) {
        if (!jwtProvider.validateRefreshToken(refreshToken)) {
            throw new IllegalArgumentException("Invalid refresh token");
        }
        Claims claims = jwtProvider.getClaims(refreshToken);
        UUID userId = UUID.fromString(claims.getSubject());

        User user = userService.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        String newAccessToken = jwtProvider.generateAccessToken(user.getId(), user.getLogin(), user.getRoles());
        String newRefreshToken = jwtProvider.generateRefreshToken(user.getId());

        return new JwtResponse(newAccessToken, newRefreshToken, user.getId(), user.getLogin(), user.getRoles());
    }

    public JwtResponse refreshRefreshToken(String refreshToken) {
        return refreshAccessToken(refreshToken);
    }

    public JwtAuthentication getAuthentication(String token) {
        if (!jwtProvider.validateAccessToken(token)) {
            throw new IllegalArgumentException("Invalid access token");
        }
        Claims claims = jwtProvider.getClaims(token);
        return jwtUtil.createAuthentication(claims);
    }

    public boolean register(SignUpRequest request) {
        if (userService.existsByLogin(request.getLogin())) {
            return false;
        }
        userService.register(request.getLogin(), request.getPassword());
        return true;
    }
}