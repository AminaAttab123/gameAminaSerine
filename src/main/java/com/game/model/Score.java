package com.game.model;

import java.time.LocalDateTime;

public class Score {

    private Long id;
    private Player player;
    private Long playerId;
    private int points;
    private String difficulty;
    private LocalDateTime achievedAt;

    public Score() {
        this.achievedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Player getPlayer() { return player; }
    public void setPlayer(Player player) {
        this.player = player;
        if (player != null) this.playerId = player.getId();
    }

    public Long getPlayerId() { return playerId; }
    public void setPlayerId(Long playerId) { this.playerId = playerId; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public LocalDateTime getAchievedAt() { return achievedAt; }
    public void setAchievedAt(LocalDateTime achievedAt) { this.achievedAt = achievedAt; }
}