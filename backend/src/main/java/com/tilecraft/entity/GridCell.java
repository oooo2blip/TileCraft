package com.tilecraft.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "grid_cells", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"userId", "x", "y"}))
public class GridCell {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long userId;
    
    @Column(nullable = false)
    private Integer x;
    
    @Column(nullable = false)
    private Integer y;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CellType type = CellType.EMPTY;
    
    @Transient
    private CellStatus status = CellStatus.NORMAL;
    
    @Transient
    private Integer clusterSize;
    
    @Transient
    private Boolean hasFarmCombinationBonus = false;
    
    @Transient
    private Integer powerConsumptionReduction = 0;
    
    public enum CellType {
        EMPTY,
        FARM,
        POWER,
        FACTORY
    }
    
    public enum CellStatus {
        NORMAL,
        ENHANCED,
        SHUTDOWN
    }
    
    public GridCell() {}
    
    public GridCell(Long userId, Integer x, Integer y) {
        this.userId = userId;
        this.x = x;
        this.y = y;
        this.type = CellType.EMPTY;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public Integer getX() {
        return x;
    }
    
    public void setX(Integer x) {
        this.x = x;
    }
    
    public Integer getY() {
        return y;
    }
    
    public void setY(Integer y) {
        this.y = y;
    }
    
    public CellType getType() {
        return type;
    }
    
    public void setType(CellType type) {
        this.type = type;
    }
    
    public CellStatus getStatus() {
        return status;
    }
    
    public void setStatus(CellStatus status) {
        this.status = status;
    }
    
    public Integer getClusterSize() {
        return clusterSize;
    }
    
    public void setClusterSize(Integer clusterSize) {
        this.clusterSize = clusterSize;
    }
    
    public Boolean getHasFarmCombinationBonus() {
        return hasFarmCombinationBonus;
    }
    
    public void setHasFarmCombinationBonus(Boolean hasFarmCombinationBonus) {
        this.hasFarmCombinationBonus = hasFarmCombinationBonus;
    }
    
    public Integer getPowerConsumptionReduction() {
        return powerConsumptionReduction;
    }
    
    public void setPowerConsumptionReduction(Integer powerConsumptionReduction) {
        this.powerConsumptionReduction = powerConsumptionReduction;
    }
}
