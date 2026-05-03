package com.game.model;

import java.time.LocalDateTime;

// Classe simple — pas d'annotations JPA ici
// Dans Spring MVC normal, on écrit le SQL nous-mêmes
public class Player {

    private Long id;
    private String username;
    private int totalScore;
    private LocalDateTime createdAt;

    // Constructeur vide
    public Player() {}

    // Constructeur rapide
    public Player(String username) {
        this.username = username;
        this.totalScore = 0;
        this.createdAt = LocalDateTime.now();
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public int getTotalScore() { return totalScore; }
    public void setTotalScore(int totalScore) { this.totalScore = totalScore; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}