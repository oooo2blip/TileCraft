package com.tilecraft.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String username;
    
    @Column(nullable = false)
    private String password;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private Integer food = 150;
    
    @Column(nullable = false)
    private Integer turn = 1;
    
    @Column(nullable = false)
    private Integer maxTurn = 10;
    
    @Column(nullable = false)
    private Integer targetFood = 300;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GameStatus status = GameStatus.PLAYING;
    
    public enum GameStatus {
        PLAYING,
        WIN,
        LOSE
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (food == null) {
            food = 150;
        }
        if (turn == null) {
            turn = 1;
        }
    }
    
    public User() {}
    
    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public Integer getFood() {
        return food;
    }
    
    public void setFood(Integer food) {
        this.food = food;
    }
    
    public Integer getTurn() {
        return turn;
    }
    
    public void setTurn(Integer turn) {
        this.turn = turn;
    }
    
    public Integer getMaxTurn() {
        return maxTurn;
    }
    
    public void setMaxTurn(Integer maxTurn) {
        this.maxTurn = maxTurn;
    }
    
    public Integer getTargetFood() {
        return targetFood;
    }
    
    public void setTargetFood(Integer targetFood) {
        this.targetFood = targetFood;
    }
    
    public GameStatus getStatus() {
        return status;
    }
    
    public void setStatus(GameStatus status) {
        this.status = status;
    }
}
