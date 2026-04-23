package com.example.game.datasource.repository;

import com.example.game.domain.model.Game;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface GameRepository extends CrudRepository<Game, UUID> {
    Iterable<Game> findByState(Game.GameState state);

    @Query("SELECT g FROM Game g WHERE (g.player1Id = :userId OR g.player2Id = :userId) " +
            "AND (g.state = 'PLAYER_1_WIN' OR g.state = 'PLAYER_2_WIN' OR g.state = 'DRAW') " +
            "ORDER BY g.createdAt DESC")
    List<Game> findFinishedGamesByUser(@Param("userId") UUID userId);

    @Query(value = """
    SELECT u.id as userId, u.login, 
           COUNT(CASE WHEN (g.state = 'PLAYER_1_WIN' AND g.player1id = u.id) OR (g.state = 'PLAYER_2_WIN' AND g.player2id = u.id) THEN 1 END) * 100.0 / 
           NULLIF(COUNT(CASE WHEN g.state IN ('PLAYER_1_WIN', 'PLAYER_2_WIN', 'DRAW') 
                      AND (g.player1id = u.id OR g.player2id = u.id) THEN 1 END), 0) as winRate
    FROM users u
    JOIN games g ON u.id = g.player1id OR u.id = g.player2id
    WHERE g.state IN ('PLAYER_1_WIN', 'PLAYER_2_WIN', 'DRAW')
    GROUP BY u.id, u.login
    ORDER BY winRate DESC
    LIMIT :limit
""", nativeQuery = true)
    List<Object[]> getTopPlayers(@Param("limit") int limit);
}