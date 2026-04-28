package com.tilecraft.dto;

import com.tilecraft.entity.GridCell;
import java.util.List;

public class GridResponse {
    
    private List<GridCell> cells;
    private Integer food;
    private Integer turn;
    
    public GridResponse(List<GridCell> cells, Integer food, Integer turn) {
        this.cells = cells;
        this.food = food;
        this.turn = turn;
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
}
