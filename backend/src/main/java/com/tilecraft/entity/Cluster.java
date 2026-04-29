package com.tilecraft.entity;

import java.util.ArrayList;
import java.util.List;

public class Cluster {
    
    private Long id;
    private GridCell.CellType type;
    private List<GridCell> cells;
    private int size;
    private int baseBonus;
    private int stackBonus;
    private int totalBonus;
    
    public Cluster() {
        this.cells = new ArrayList<>();
        this.size = 0;
        this.baseBonus = 0;
        this.stackBonus = 0;
        this.totalBonus = 0;
    }
    
    public Cluster(GridCell.CellType type) {
        this();
        this.type = type;
    }
    
    public void addCell(GridCell cell) {
        this.cells.add(cell);
        this.size = this.cells.size();
    }
    
    public void calculateFarmBonuses() {
        if (type != GridCell.CellType.FARM) {
            return;
        }
        
        this.baseBonus = 0;
        this.stackBonus = 0;
        
        if (size >= 3) {
            this.baseBonus = 5 * size;
        }
        if (size >= 5) {
            this.stackBonus = 5 * size;
        }
        
        this.totalBonus = this.baseBonus + this.stackBonus;
    }
    
    public boolean containsCell(int x, int y) {
        return cells.stream().anyMatch(c -> c.getX() == x && c.getY() == y);
    }
    
    public List<int[]> getCellPositions() {
        List<int[]> positions = new ArrayList<>();
        for (GridCell cell : cells) {
            positions.add(new int[]{cell.getX(), cell.getY()});
        }
        return positions;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public GridCell.CellType getType() {
        return type;
    }
    
    public void setType(GridCell.CellType type) {
        this.type = type;
    }
    
    public List<GridCell> getCells() {
        return cells;
    }
    
    public void setCells(List<GridCell> cells) {
        this.cells = cells;
        this.size = cells != null ? cells.size() : 0;
    }
    
    public int getSize() {
        return size;
    }
    
    public void setSize(int size) {
        this.size = size;
    }
    
    public int getBaseBonus() {
        return baseBonus;
    }
    
    public void setBaseBonus(int baseBonus) {
        this.baseBonus = baseBonus;
    }
    
    public int getStackBonus() {
        return stackBonus;
    }
    
    public void setStackBonus(int stackBonus) {
        this.stackBonus = stackBonus;
    }
    
    public int getTotalBonus() {
        return totalBonus;
    }
    
    public void setTotalBonus(int totalBonus) {
        this.totalBonus = totalBonus;
    }
}
