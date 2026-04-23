package com.example.game.web.model;

import java.util.Set;
import java.util.UUID;

import com.example.game.domain.model.Role;

public class JwtResponse {
    private String accessToken;
    private String refreshToken;
    private String type = "Bearer";
    private UUID id;
    private String login;
    private Set<Role> roles;

    public JwtResponse(String accessToken, String refreshToken, UUID id, String login, Set<Role> roles) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.id = id;
        this.login = login;
        this.roles = roles;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public String getType() {
        return type;
    }

    public UUID getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }

    public Set<Role> getRoles() {
        return roles;
    }
}
