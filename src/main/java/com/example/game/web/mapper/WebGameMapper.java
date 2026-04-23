package com.example.game.web.mapper;

import com.example.game.domain.model.Game;
import com.example.game.web.model.GameResponse;

import java.util.UUID;
import java.time.LocalDateTime;

public class WebGameMapper {

    public GameResponse toResponse(Game game, boolean gameOver, String result) {
        String stateStr = game.getState() != null ? game.getState().name() : null;
        UUID currentPlayerId = null;
        if (game.getState() == Game.GameState.PLAYER_1_TURN) {
            currentPlayerId = game.getPlayer1Id();
        } else if (game.getState() == Game.GameState.PLAYER_2_TURN) {
            currentPlayerId = game.getPlayer2Id();
        }

        UUID winnerId = null;
        if (game.getState() == Game.GameState.PLAYER_1_WIN) {
            winnerId = game.getPlayer1Id();
        } else if (game.getState() == Game.GameState.PLAYER_2_WIN) {
            winnerId = game.getPlayer2Id();
        }

        return new GameResponse(
                game.getId(),
                game.getBoard().getGrid(),
                gameOver,
                result,
                stateStr,
                currentPlayerId,
                winnerId,
                game.getCreatedAt()
        );
    }
}