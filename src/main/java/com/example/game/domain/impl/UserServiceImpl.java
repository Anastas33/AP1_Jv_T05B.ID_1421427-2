package com.example.game.domain.impl;

import com.example.game.domain.model.User;
import com.example.game.domain.service.UserService;
import com.example.game.datasource.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Optional<User> findByLogin(String login) {
        return userRepository.findByLogin(login);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return userRepository.findById(id);
    }

    @Override
    public User register(String login, String rawPassword) {
        if (userRepository.findByLogin(login).isPresent()) {
            throw new IllegalArgumentException("User already exists");
        }
        User user = new User(
                UUID.randomUUID(),
                login,
                passwordEncoder.encode(rawPassword)
        );
        return userRepository.save(user);
    }

    @Override
    public boolean existsByLogin(String login) {
        return userRepository.findByLogin(login).isPresent();
    }
}