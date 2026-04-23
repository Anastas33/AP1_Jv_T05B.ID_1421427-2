package com.example.game.security;

import com.example.game.domain.model.Role;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import java.util.ArrayList;

public class JwtAuthentication extends AbstractAuthenticationToken {
    private final UUID principal;
    private final Collection<GrantedAuthority> authorities;
    private final boolean authenticated;

    public JwtAuthentication(UUID principal, Set<Role> roles, boolean authenticated) {
        super(null);

        this.principal = principal;
        this.authenticated = authenticated;

        this.authorities = new ArrayList<>(roles);

        setAuthenticated(authenticated);
    }

    @Override
    public Object getCredentials() {
        return null;
    }

    @Override
    public Object getPrincipal() {
        return principal;
    }

    @Override
    public String getName() {
        return principal.toString();
    }

    @Override
    public Collection<GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public boolean isAuthenticated() {
        return authenticated;
    }
}