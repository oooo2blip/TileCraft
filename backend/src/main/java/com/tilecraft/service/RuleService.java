package com.tilecraft.service;

import com.tilecraft.dto.TurnPreview;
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
    public TurnCalculationResult advanceTurn(Long userId, int currentFood) {
        List<GridCell> cells = gridCellRepository.findByUserId(userId);
        
        Map<String, GridCell> cellMap = new HashMap<>();
        for (GridCell cell : cells) {
            cell.setStatus(GridCell.CellStatus.NORMAL);
            String key = cell.getX() + "," + cell.getY();
            cellMap.put(key, cell);
        }
        
        int enhancedFarmCount = 0;
        int normalFarmCount = 0;
        List<GridCell> poweredFactories = new ArrayList<>();
        List<GridCell> unpoweredFactories = new ArrayList<>();
        
        for (GridCell cell : cells) {
            if (cell.getType() == GridCell.CellType.FARM) {
                boolean hasAdjacentPower = hasAdjacentPower(cell, cellMap);
                if (hasAdjacentPower) {
                    cell.setStatus(GridCell.CellStatus.ENHANCED);
                    enhancedFarmCount++;
                } else {
                    normalFarmCount++;
                }
            }
            
            if (cell.getType() == GridCell.CellType.FACTORY) {
                boolean hasAdjacentPower = hasAdjacentPower(cell, cellMap);
                if (hasAdjacentPower) {
                    poweredFactories.add(cell);
                } else {
                    unpoweredFactories.add(cell);
                }
            }
        }
        
        int farmOutput = (normalFarmCount * FARM_BASE_OUTPUT) + (enhancedFarmCount * FARM_BASE_OUTPUT * 2);
        
        int availableFood = currentFood + farmOutput;
        int requiredConsumption = poweredFactories.size() * FACTORY_FOOD_CONSUMPTION;
        
        int activeFactoryCount = 0;
        int shutdownFactoryCount = 0;
        List<String> shutdownFactoryPositions = new ArrayList<>();
        int factoryConsumption = 0;
        
        for (GridCell factory : unpoweredFactories) {
            factory.setStatus(GridCell.CellStatus.SHUTDOWN);
            shutdownFactoryCount++;
            shutdownFactoryPositions.add(String.format("(%d,%d)", factory.getX(), factory.getY()));
        }
        
        if (availableFood >= requiredConsumption) {
            activeFactoryCount = poweredFactories.size();
            factoryConsumption = requiredConsumption;
        } else {
            for (GridCell factory : poweredFactories) {
                factory.setStatus(GridCell.CellStatus.SHUTDOWN);
                shutdownFactoryCount++;
                shutdownFactoryPositions.add(String.format("(%d,%d)", factory.getX(), factory.getY()));
            }
            factoryConsumption = 0;
        }
        
        int newFood = currentFood + farmOutput - factoryConsumption;
        if (newFood < 0) {
            newFood = 0;
        }
        
        return new TurnCalculationResult(
            cells, newFood, farmOutput, factoryConsumption,
            enhancedFarmCount, normalFarmCount,
            activeFactoryCount, shutdownFactoryCount,
            shutdownFactoryPositions
        );
    }
    
    public TurnPreview calculatePreview(Long userId, int currentFood) {
        List<GridCell> cells = gridCellRepository.findByUserId(userId);
        
        Map<String, GridCell> cellMap = new HashMap<>();
        for (GridCell cell : cells) {
            String key = cell.getX() + "," + cell.getY();
            cellMap.put(key, cell);
        }
        
        int enhancedFarmCount = 0;
        int normalFarmCount = 0;
        int poweredFactoryCount = 0;
        int unpoweredFactoryCount = 0;
        
        for (GridCell cell : cells) {
            if (cell.getType() == GridCell.CellType.FARM) {
                boolean hasAdjacentPower = hasAdjacentPower(cell, cellMap);
                if (hasAdjacentPower) {
                    enhancedFarmCount++;
                } else {
                    normalFarmCount++;
                }
            }
            
            if (cell.getType() == GridCell.CellType.FACTORY) {
                boolean hasAdjacentPower = hasAdjacentPower(cell, cellMap);
                if (hasAdjacentPower) {
                    poweredFactoryCount++;
                } else {
                    unpoweredFactoryCount++;
                }
            }
        }
        
        int expectedFarmOutput = (normalFarmCount * FARM_BASE_OUTPUT) + (enhancedFarmCount * FARM_BASE_OUTPUT * 2);
        
        int availableFood = currentFood + expectedFarmOutput;
        int requiredConsumption = poweredFactoryCount * FACTORY_FOOD_CONSUMPTION;
        
        int activeFactoryCount;
        int shutdownFactoryCount;
        int expectedFactoryConsumption;
        
        if (availableFood >= requiredConsumption) {
            activeFactoryCount = poweredFactoryCount;
            shutdownFactoryCount = unpoweredFactoryCount;
            expectedFactoryConsumption = requiredConsumption;
        } else {
            activeFactoryCount = 0;
            shutdownFactoryCount = poweredFactoryCount + unpoweredFactoryCount;
            expectedFactoryConsumption = 0;
        }
        
        int expectedFoodAfterTurn = currentFood + expectedFarmOutput - expectedFactoryConsumption;
        if (expectedFoodAfterTurn < 0) {
            expectedFoodAfterTurn = 0;
        }
        
        return new TurnPreview(
            expectedFarmOutput,
            expectedFactoryConsumption,
            currentFood,
            expectedFoodAfterTurn,
            activeFactoryCount,
            shutdownFactoryCount,
            enhancedFarmCount,
            normalFarmCount
        );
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
    
    public static class TurnCalculationResult {
        private final List<GridCell> cells;
        private final int newFood;
        private final int farmOutput;
        private final int factoryConsumption;
        private final int enhancedFarmCount;
        private final int normalFarmCount;
        private final int activeFactoryCount;
        private final int shutdownFactoryCount;
        private final List<String> shutdownFactoryPositions;
        
        public TurnCalculationResult(List<GridCell> cells, int newFood, int farmOutput, 
                                      int factoryConsumption, int enhancedFarmCount, int normalFarmCount,
                                      int activeFactoryCount, int shutdownFactoryCount,
                                      List<String> shutdownFactoryPositions) {
            this.cells = cells;
            this.newFood = newFood;
            this.farmOutput = farmOutput;
            this.factoryConsumption = factoryConsumption;
            this.enhancedFarmCount = enhancedFarmCount;
            this.normalFarmCount = normalFarmCount;
            this.activeFactoryCount = activeFactoryCount;
            this.shutdownFactoryCount = shutdownFactoryCount;
            this.shutdownFactoryPositions = shutdownFactoryPositions;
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
        
        public int getEnhancedFarmCount() {
            return enhancedFarmCount;
        }
        
        public int getNormalFarmCount() {
            return normalFarmCount;
        }
        
        public int getActiveFactoryCount() {
            return activeFactoryCount;
        }
        
        public int getShutdownFactoryCount() {
            return shutdownFactoryCount;
        }
        
        public List<String> getShutdownFactoryPositions() {
            return shutdownFactoryPositions;
        }
    }
}
