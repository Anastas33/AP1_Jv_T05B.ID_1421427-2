package com.example.game.domain.service;

import com.example.game.domain.model.Game;
import com.example.game.web.model.LeaderboardEntry;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

public interface GameService {
    Game createGame(UUID creatorId, boolean vsComputer);
    Game joinGame(UUID gameId, UUID playerId);
    Iterable<Game> getAvailableGames();
    Game getGameById(UUID gameId);
    Game makeMove(UUID gameId, UUID playerId, int x, int y);
    Game makeComputerMove(Game currentGame);
    boolean isGameOver(Game game);
    String determineResult(Game game);
    Optional<Game> getStoredGame(UUID id);
    List<Game> getFinishedGames(UUID userId);
    List<LeaderboardEntry> getTopPlayers(int limit);
}