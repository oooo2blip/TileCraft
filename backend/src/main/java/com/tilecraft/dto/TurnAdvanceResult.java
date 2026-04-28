package com.tilecraft.dto;

import com.tilecraft.entity.GridCell;
import java.util.List;

public class TurnAdvanceResult {
    
    private List<GridCell> cells;
    private Integer food;
    private Integer turn;
    private Integer oldTurn;
    private Integer newTurn;
    private Integer oldFood;
    private Integer newFood;
    private Integer farmOutput;
    private Integer factoryConsumption;
    private List<String> shutdownFactories;
    
    public TurnAdvanceResult() {}
    
    public TurnAdvanceResult(List<GridCell> cells, Integer food, Integer turn,
                             Integer oldTurn, Integer newTurn,
                             Integer oldFood, Integer newFood,
                             Integer farmOutput, Integer factoryConsumption,
                             List<String> shutdownFactories) {
        this.cells = cells;
        this.food = food;
        this.turn = turn;
        this.oldTurn = oldTurn;
        this.newTurn = newTurn;
        this.oldFood = oldFood;
        this.newFood = newFood;
        this.farmOutput = farmOutput;
        this.factoryConsumption = factoryConsumption;
        this.shutdownFactories = shutdownFactories;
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
    
    public Integer getOldTurn() {
        return oldTurn;
    }
    
    public void setOldTurn(Integer oldTurn) {
        this.oldTurn = oldTurn;
    }
    
    public Integer getNewTurn() {
        return newTurn;
    }
    
    public void setNewTurn(Integer newTurn) {
        this.newTurn = newTurn;
    }
    
    public Integer getOldFood() {
        return oldFood;
    }
    
    public void setOldFood(Integer oldFood) {
        this.oldFood = oldFood;
    }
    
    public Integer getNewFood() {
        return newFood;
    }
    
    public void setNewFood(Integer newFood) {
        this.newFood = newFood;
    }
    
    public Integer getFarmOutput() {
        return farmOutput;
    }
    
    public void setFarmOutput(Integer farmOutput) {
        this.farmOutput = farmOutput;
    }
    
    public Integer getFactoryConsumption() {
        return factoryConsumption;
    }
    
    public void setFactoryConsumption(Integer factoryConsumption) {
        this.factoryConsumption = factoryConsumption;
    }
    
    public List<String> getShutdownFactories() {
        return shutdownFactories;
    }
    
    public void setShutdownFactories(List<String> shutdownFactories) {
        this.shutdownFactories = shutdownFactories;
    }
}
