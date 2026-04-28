package com.tilecraft.service;

import com.tilecraft.entity.GridCell;
import com.tilecraft.repository.GridCellRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RuleService {
    
    private static final int FARM_BASE_OUTPUT = 10;
    private static final int FACTORY_FOOD_CONSUMPTION = 5;
    
    @Autowired
    private GridCellRepository gridCellRepository;
    
    @Transactional
    public TurnResult advanceTurn(Long userId, int currentFood) {
        List<GridCell> cells = gridCellRepository.findByUserId(userId);
        
        Map<String, GridCell> cellMap = new HashMap<>();
        for (GridCell cell : cells) {
            cell.setStatus(GridCell.CellStatus.NORMAL);
            String key = cell.getX() + "," + cell.getY();
            cellMap.put(key, cell);
        }
        
        int totalFoodChange = 0;
        
        int farmOutput = calculateFarmOutput(cells, cellMap);
        totalFoodChange += farmOutput;
        
        int factoryConsumption = calculateFactoryConsumption(cells, cellMap);
        totalFoodChange -= factoryConsumption;
        
        int newFood = currentFood + totalFoodChange;
        if (newFood < 0) {
            newFood = 0;
        }
        
        return new TurnResult(cells, newFood, farmOutput, factoryConsumption);
    }
    
    public void updateCellStatuses(List<GridCell> cells) {
        Map<String, GridCell> cellMap = new HashMap<>();
        for (GridCell cell : cells) {
            cell.setStatus(GridCell.CellStatus.NORMAL);
            String key = cell.getX() + "," + cell.getY();
            cellMap.put(key, cell);
        }
        
        for (GridCell cell : cells) {
            if (cell.getType() == GridCell.CellType.FARM) {
                boolean hasAdjacentPower = hasAdjacentPower(cell, cellMap);
                if (hasAdjacentPower) {
                    cell.setStatus(GridCell.CellStatus.ENHANCED);
                }
            }
            
            if (cell.getType() == GridCell.CellType.FACTORY) {
                boolean hasAdjacentPower = hasAdjacentPower(cell, cellMap);
                if (!hasAdjacentPower) {
                    cell.setStatus(GridCell.CellStatus.SHUTDOWN);
                }
            }
        }
    }
    
    private int calculateFarmOutput(List<GridCell> cells, Map<String, GridCell> cellMap) {
        int totalOutput = 0;
        
        for (GridCell cell : cells) {
            if (cell.getType() == GridCell.CellType.FARM) {
                boolean hasAdjacentPower = hasAdjacentPower(cell, cellMap);
                if (hasAdjacentPower) {
                    totalOutput += FARM_BASE_OUTPUT * 2;
                    cell.setStatus(GridCell.CellStatus.ENHANCED);
                } else {
                    totalOutput += FARM_BASE_OUTPUT;
                }
            }
        }
        
        return totalOutput;
    }
    
    private int calculateFactoryConsumption(List<GridCell> cells, Map<String, GridCell> cellMap) {
        int totalConsumption = 0;
        
        for (GridCell cell : cells) {
            if (cell.getType() == GridCell.CellType.FACTORY) {
                boolean hasAdjacentPower = hasAdjacentPower(cell, cellMap);
                if (hasAdjacentPower) {
                    totalConsumption += FACTORY_FOOD_CONSUMPTION;
                } else {
                    cell.setStatus(GridCell.CellStatus.SHUTDOWN);
                }
            }
        }
        
        return totalConsumption;
    }
    
    private boolean hasAdjacentPower(GridCell cell, Map<String, GridCell> cellMap) {
        List<GridCell> adjacentCells = getAdjacentCells(cell, cellMap);
        return adjacentCells.stream()
                .anyMatch(c -> c.getType() == GridCell.CellType.POWER);
    }
    
    private List<GridCell> getAdjacentCells(GridCell cell, Map<String, GridCell> cellMap) {
        List<GridCell> adjacent = new ArrayList<>();
        int x = cell.getX();
        int y = cell.getY();
        
        String[] directions = {
            (x - 1) + "," + y,
            (x + 1) + "," + y,
            x + "," + (y - 1),
            x + "," + (y + 1)
        };
        
        for (String key : directions) {
            if (cellMap.containsKey(key)) {
                adjacent.add(cellMap.get(key));
            }
        }
        
        return adjacent;
    }
    
    public static class TurnResult {
        private final List<GridCell> cells;
        private final int newFood;
        private final int farmOutput;
        private final int factoryConsumption;
        
        public TurnResult(List<GridCell> cells, int newFood, int farmOutput, int factoryConsumption) {
            this.cells = cells;
            this.newFood = newFood;
            this.farmOutput = farmOutput;
            this.factoryConsumption = factoryConsumption;
        }
        
        public List<GridCell> getCells() {
            return cells;
        }
        
        public int getNewFood() {
            return newFood;
        }
        
        public int getFarmOutput() {
            return farmOutput;
        }
        
        public int getFactoryConsumption() {
            return factoryConsumption;
        }
    }
}
