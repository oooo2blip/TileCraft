package com.tilecraft.dto;

public class TurnPreview {
    
    private Integer expectedFarmOutput;
    private Integer expectedFactoryConsumption;
    private Integer currentFood;
    private Integer expectedFoodAfterTurn;
    private Integer activeFactoryCount;
    private Integer shutdownFactoryCount;
    private Integer enhancedFarmCount;
    private Integer normalFarmCount;
    
    public TurnPreview() {}
    
    public TurnPreview(Integer expectedFarmOutput, Integer expectedFactoryConsumption,
                       Integer currentFood, Integer expectedFoodAfterTurn,
                       Integer activeFactoryCount, Integer shutdownFactoryCount,
                       Integer enhancedFarmCount, Integer normalFarmCount) {
        this.expectedFarmOutput = expectedFarmOutput;
        this.expectedFactoryConsumption = expectedFactoryConsumption;
        this.currentFood = currentFood;
        this.expectedFoodAfterTurn = expectedFoodAfterTurn;
        this.activeFactoryCount = activeFactoryCount;
        this.shutdownFactoryCount = shutdownFactoryCount;
        this.enhancedFarmCount = enhancedFarmCount;
        this.normalFarmCount = normalFarmCount;
    }
    
    public Integer getExpectedFarmOutput() {
        return expectedFarmOutput;
    }
    
    public void setExpectedFarmOutput(Integer expectedFarmOutput) {
        this.expectedFarmOutput = expectedFarmOutput;
    }
    
    public Integer getExpectedFactoryConsumption() {
        return expectedFactoryConsumption;
    }
    
    public void setExpectedFactoryConsumption(Integer expectedFactoryConsumption) {
        this.expectedFactoryConsumption = expectedFactoryConsumption;
    }
    
    public Integer getCurrentFood() {
        return currentFood;
    }
    
    public void setCurrentFood(Integer currentFood) {
        this.currentFood = currentFood;
    }
    
    public Integer getExpectedFoodAfterTurn() {
        return expectedFoodAfterTurn;
    }
    
    public void setExpectedFoodAfterTurn(Integer expectedFoodAfterTurn) {
        this.expectedFoodAfterTurn = expectedFoodAfterTurn;
    }
    
    public Integer getActiveFactoryCount() {
        return activeFactoryCount;
    }
    
    public void setActiveFactoryCount(Integer activeFactoryCount) {
        this.activeFactoryCount = activeFactoryCount;
    }
    
    public Integer getShutdownFactoryCount() {
        return shutdownFactoryCount;
    }
    
    public void setShutdownFactoryCount(Integer shutdownFactoryCount) {
        this.shutdownFactoryCount = shutdownFactoryCount;
    }
    
    public Integer getEnhancedFarmCount() {
        return enhancedFarmCount;
    }
    
    public void setEnhancedFarmCount(Integer enhancedFarmCount) {
        this.enhancedFarmCount = enhancedFarmCount;
    }
    
    public Integer getNormalFarmCount() {
        return normalFarmCount;
    }
    
    public void setNormalFarmCount(Integer normalFarmCount) {
        this.normalFarmCount = normalFarmCount;
    }
}
