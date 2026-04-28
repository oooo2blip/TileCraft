package com.tilecraft.dto;

public class JwtResponse {
    
    private String token;
    private String type = "Bearer";
    private Long userId;
    private String username;
    private Integer food;
    private Integer turn;
    
    public JwtResponse(String token, Long userId, String username, Integer food, Integer turn) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.food = food;
        this.turn = turn;
    }
    
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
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
}
