package com.example.game.domain.service;

import com.example.game.domain.model.User;
import java.util.Optional;
import java.util.UUID;

public interface UserService {
    Optional<User> findByLogin(String login);
    Optional<User> findById(UUID id);
    User register(String login, String rawPassword);
    boolean existsByLogin(String login);
}
