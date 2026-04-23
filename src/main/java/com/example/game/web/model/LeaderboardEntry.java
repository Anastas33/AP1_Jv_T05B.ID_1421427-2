package com.example.game.web.model;

import java.util.UUID;

public class LeaderboardEntry {
    private UUID userId;
    private String login;
    private double winRate; // Процент побед

    public LeaderboardEntry(UUID userId, String login, double winRate) {
        this.userId = userId;
        this.login = login;
        this.winRate = winRate;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getLogin() {
        return login;
    }

    public double getWinRate() {
        return winRate;
    }
}
