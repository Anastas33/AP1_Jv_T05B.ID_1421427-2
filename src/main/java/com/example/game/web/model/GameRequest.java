package com.example.game.web.model;

import java.util.UUID;

public class GameRequest {
    private UUID id;
    private int[][] board;
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public int[][] getBoard() { return board; }
    public void setBoard(int[][] board) { this.board = board; }
}

