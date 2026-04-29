package com.tilecraft.dto;

import com.tilecraft.entity.GridCell;
import java.util.List;

public class GridResponse {
    
    private List<GridCell> cells;
    private Integer food;
    private Integer turn;
    private Integer maxTurn;
    private Integer targetFood;
    private String status;
    private Boolean isWin;
    private Boolean isLose;
    
    public GridResponse(List<GridCell> cells, Integer food, Integer turn, 
                      Integer maxTurn, Integer targetFood, String status) {
        this.cells = cells;
        this.food = food;
        this.turn = turn;
        this.maxTurn = maxTurn;
        this.targetFood = targetFood;
        this.status = status;
        this.isWin = "WIN".equals(status);
        this.isLose = "LOSE".equals(status);
    }
    
    public List<GridCell> getCells() {
        return cells;
    }
    
    public void setCells(List<GridCell> cells) {
        this.cells = cells;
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
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Boolean getIsWin() {
        return isWin;
    }
    
    public void setIsWin(Boolean isWin) {
        this.isWin = isWin;
    }
    
    public Boolean getIsLose() {
        return isLose;
    }
    
    public void setIsLose(Boolean isLose) {
        this.isLose = isLose;
    }
}
