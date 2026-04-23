package com.example.game.domain.model;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "games")
public class Game {
    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    private GameState state;

    private UUID player1Id;
    private UUID player2Id;

    private int player1Symbol;
    private int player2Symbol;

    @Column(columnDefinition = "TEXT")
    private String boardJson;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Game() { this.createdAt = LocalDateTime.now(); }

    public Game(UUID id, UUID creatorId, boolean vsComputer) {
        this.id = id;
        this.player1Id = creatorId;
        this.player1Symbol = 1;

        if (vsComputer) {
            this.player2Id = null;
            this.player2Symbol = -1;
            this.state = GameState.PLAYER_1_TURN;
        } else {
            this.player2Id = null;
            this.player2Symbol = -1;
            this.state = GameState.WAITING;
        }

        this.boardJson = toJson(new Board(3));
        this.createdAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public GameState getState() { return state; }
    public void setState(GameState state) { this.state = state; }

    public UUID getPlayer1Id() { return player1Id; }
    public UUID getPlayer2Id() { return player2Id; }
    public void setPlayer2Id(UUID player2Id) { this.player2Id = player2Id; }

    public int getPlayer1Symbol() { return player1Symbol; }
    public int getPlayer2Symbol() { return player2Symbol; }
    public void setPlayer2Symbol(int player2Symbol) { this.player2Symbol = player2Symbol; }

    public String getBoardJson() { return boardJson; }
    public void setBoardJson(String boardJson) { this.boardJson = boardJson; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public Board getBoard() {
        if (boardJson == null) return new Board(3);
        try {
            ObjectMapper mapper = new ObjectMapper();
            int[][] grid = mapper.readValue(boardJson, int[][].class);
            return new Board(grid);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error deserializing board", e);
        }
    }

    public void setBoard(Board board) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            this.boardJson = mapper.writeValueAsString(board.getGrid());
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error serializing board", e);
        }
    }

    private String toJson(Board board) {
        try {
            return new ObjectMapper().writeValueAsString(board.getGrid());
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public enum GameState {
        WAITING,
        PLAYER_1_TURN,
        PLAYER_2_TURN,
        DRAW,
        PLAYER_1_WIN,
        PLAYER_2_WIN
    }
}