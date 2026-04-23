package com.example.game.web.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class GameResponse {
    private UUID id;
    private int[][] board;
    private boolean gameOver;
    private String result;
    private String state;
    private UUID currentPlayerId;
    private UUID winnerId;
    private LocalDateTime createdAt;

    public GameResponse(UUID id, int[][] board, boolean gameOver, String result, String state,
                        UUID currentPlayerId, UUID winnerId, LocalDateTime createdAt) {
        this.id = id;
        this.board = board;
        this.gameOver = gameOver;
        this.result = result;
        this.state = state;
        this.currentPlayerId = currentPlayerId;
        this.winnerId = winnerId;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public int[][] getBoard() { return board; }
    public boolean isGameOver() { return gameOver; }
    public String getResult() { return result; }
    public String getState() { return state; }
    public UUID getCurrentPlayerId() { return currentPlayerId; }
    public UUID getWinnerId() { return winnerId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}