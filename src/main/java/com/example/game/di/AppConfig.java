package com.example.game.di;

import com.example.game.domain.service.GameService;
import com.example.game.domain.impl.GameServiceImpl;
import com.example.game.datasource.repository.GameRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public GameService gameService(GameRepository gameRepository) {
        return new GameServiceImpl(gameRepository);
    }
}