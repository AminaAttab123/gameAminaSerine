package com.game.model;

import java.time.LocalDateTime;

public class GameSession {

    private Long id;
    private Player player;       // l'objet Player complet
    private Long playerId;       // l'ID stocké en base
    private int secretNumber;
    private int attemptsLeft;
    private int maxAttempts;
    private String difficulty;
    private int rangeMax;
    private boolean completed;
    private boolean won;
    private int score;
    private LocalDateTime savedAt;

    public GameSession() {}

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Player getPlayer() { return player; }
    public void setPlayer(Player player) {
        this.player = player;
        if (player != null) this.playerId = player.getId();
    }

    public Long getPlayerId() { return playerId; }
    public void setPlayerId(Long playerId) { this.playerId = playerId; }

    public int getSecretNumber() { return secretNumber; }
    public void setSecretNumber(int secretNumber) { this.secretNumber = secretNumber; }

    public int getAttemptsLeft() { return attemptsLeft; }
    public void setAttemptsLeft(int attemptsLeft) { this.attemptsLeft = attemptsLeft; }

    public int getMaxAttempts() { return maxAttempts; }
    public void setMaxAttempts(int maxAttempts) { this.maxAttempts = maxAttempts; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public int getRangeMax() { return rangeMax; }
    public void setRangeMax(int rangeMax) { this.rangeMax = rangeMax; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public boolean isWon() { return won; }
    public void setWon(boolean won) { this.won = won; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public LocalDateTime getSavedAt() { return savedAt; }
    public void setSavedAt(LocalDateTime savedAt) { this.savedAt = savedAt; }
}