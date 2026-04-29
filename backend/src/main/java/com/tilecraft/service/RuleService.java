package com.tilecraft.service;

import com.tilecraft.dto.TurnPreview;
import com.tilecraft.entity.Cluster;
import com.tilecraft.entity.GridCell;
import com.tilecraft.repository.GridCellRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class RuleService {
    
    private static final int FARM_BASE_OUTPUT = 10;
    private static final int FARM_CLUSTER_BASE_BONUS = 5;
    private static final int FARM_CLUSTER_STACK_BONUS = 5;
    private static final int FARM_CLUSTER_BASE_THRESHOLD = 3;
    private static final int FARM_CLUSTER_STACK_THRESHOLD = 5;
    private static final int FACTORY_FOOD_CONSUMPTION = 5;
    private static final int FACTORY_FARM_NEIGHBOR_THRESHOLD = 2;
    private static final int FACTORY_FARM_BONUS_OUTPUT = 10;
    private static final int POWER_FACTORY_NEIGHBOR_THRESHOLD = 2;
    private static final int FACTORY_POWER_CONSUMPTION_REDUCTION = 2;
    
    @Autowired
    private GridCellRepository gridCellRepository;
    
    @Transactional
    public TurnCalculationResult advanceTurn(Long userId, int currentFood) {
        List<GridCell> cells = gridCellRepository.findByUserId(userId);
        
        TurnCalculationContext context = new TurnCalculationContext(cells, currentFood);
        
        step1IdentifyAllClusters(context);
        step2CalculateFarmClusterBonuses(context);
        step3CalculatePowerActivation(context);
        step4CalculateFactoryRunningStatus(context);
        step5CalculateCombinationBonuses(context);
        step6SettleFood(context);
        
        applyClusterSizesToCells(context);
        
        return new TurnCalculationResult(
            context.getCells(),
            context.getNewFood(),
            context.getTotalFarmOutput(),
            context.getTotalFactoryConsumption(),
            context.getEnhancedFarmCount(),
            context.getNormalFarmCount(),
            context.getActiveFactoryCount(),
            context.getShutdownFactoryCount(),
            context.getShutdownFactoryPositions()
        );
    }
    
    public TurnPreview calculatePreview(Long userId, int currentFood) {
        List<GridCell> cells = gridCellRepository.findByUserId(userId);
        
        TurnCalculationContext context = new TurnCalculationContext(cells, currentFood);
        
        step1IdentifyAllClusters(context);
        step2CalculateFarmClusterBonuses(context);
        step3CalculatePowerActivation(context);
        step4CalculateFactoryRunningStatus(context);
        step5CalculateCombinationBonuses(context);
        step6SettleFood(context);
        
        return new TurnPreview(
            context.getTotalFarmOutput(),
            context.getTotalFactoryConsumption(),
            currentFood,
            context.getNewFood(),
            context.getActiveFactoryCount(),
            context.getShutdownFactoryCount(),
            context.getEnhancedFarmCount(),
            context.getNormalFarmCount()
        );
    }
    
    public void updateCellStatuses(List<GridCell> cells) {
        TurnCalculationContext context = new TurnCalculationContext(cells, 0);
        
        Map<String, GridCell> cellMap = context.getCellMap();
        
        step1IdentifyAllClusters(context);
        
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
        
        calculateCombinationBonusStatuses(cells, cellMap);
        
        applyClusterSizesToCells(context);
    }
    
    private void calculateCombinationBonusStatuses(List<GridCell> cells, Map<String, GridCell> cellMap) {
        for (GridCell cell : cells) {
            if (cell.getType() == GridCell.CellType.FACTORY) {
                int adjacentFarmCount = countAdjacentType(cell, GridCell.CellType.FARM, cellMap);
                cell.setHasFarmCombinationBonus(adjacentFarmCount >= FACTORY_FARM_NEIGHBOR_THRESHOLD);
            }
        }
        
        Map<GridCell, Integer> powerReductions = new HashMap<>();
        for (GridCell cell : cells) {
            if (cell.getType() == GridCell.CellType.POWER) {
                int adjacentFactoryCount = countAdjacentType(cell, GridCell.CellType.FACTORY, cellMap);
                if (adjacentFactoryCount >= POWER_FACTORY_NEIGHBOR_THRESHOLD) {
                    List<GridCell> adjacentFactories = getAdjacentCells(cell, cellMap).stream()
                            .filter(c -> c.getType() == GridCell.CellType.FACTORY)
                            .toList();
                    for (GridCell factory : adjacentFactories) {
                        int currentReduction = powerReductions.getOrDefault(factory, 0);
                        powerReductions.put(factory, currentReduction + FACTORY_POWER_CONSUMPTION_REDUCTION);
                    }
                }
            }
        }
        
        for (GridCell cell : cells) {
            if (cell.getType() == GridCell.CellType.FACTORY) {
                cell.setPowerConsumptionReduction(powerReductions.getOrDefault(cell, 0));
            }
        }
    }
    
    private void step1IdentifyAllClusters(TurnCalculationContext context) {
        Map<String, GridCell> cellMap = context.getCellMap();
        Set<String> visited = new HashSet<>();
        
        for (GridCell cell : context.getCells()) {
            String key = getCellKey(cell);
            if (visited.contains(key) || cell.getType() == GridCell.CellType.EMPTY) {
                continue;
            }
            
            Cluster cluster = findClusterBFS(cell, cellMap, visited);
            context.addCluster(cluster);
        }
    }
    
    private Cluster findClusterBFS(GridCell startCell, Map<String, GridCell> cellMap, Set<String> visited) {
        GridCell.CellType targetType = startCell.getType();
        Cluster cluster = new Cluster(targetType);
        
        Queue<GridCell> queue = new LinkedList<>();
        queue.offer(startCell);
        visited.add(getCellKey(startCell));
        
        while (!queue.isEmpty()) {
            GridCell cell = queue.poll();
            cluster.addCell(cell);
            
            List<GridCell> adjacentCells = getAdjacentCells(cell, cellMap);
            for (GridCell adj : adjacentCells) {
                String adjKey = getCellKey(adj);
                if (!visited.contains(adjKey) && adj.getType() == targetType) {
                    visited.add(adjKey);
                    queue.offer(adj);
                }
            }
        }
        
        return cluster;
    }
    
    private void step2CalculateFarmClusterBonuses(TurnCalculationContext context) {
        for (Cluster cluster : context.getClusters()) {
            if (cluster.getType() == GridCell.CellType.FARM) {
                cluster.calculateFarmBonuses();
            }
        }
    }
    
    private void step3CalculatePowerActivation(TurnCalculationContext context) {
        Map<String, GridCell> cellMap = context.getCellMap();
        
        for (GridCell cell : context.getCells()) {
            if (cell.getType() == GridCell.CellType.FARM) {
                boolean hasAdjacentPower = hasAdjacentPower(cell, cellMap);
                if (hasAdjacentPower) {
                    cell.setStatus(GridCell.CellStatus.ENHANCED);
                    context.addEnhancedFarm(cell);
                } else {
                    context.addNormalFarm(cell);
                }
            }
            
            if (cell.getType() == GridCell.CellType.FACTORY) {
                boolean hasAdjacentPower = hasAdjacentPower(cell, cellMap);
                if (hasAdjacentPower) {
                    context.addPoweredFactory(cell);
                } else {
                    context.addUnpoweredFactory(cell);
                }
            }
        }
    }
    
    private void step4CalculateFactoryRunningStatus(TurnCalculationContext context) {
        List<GridCell> poweredFactories = context.getPoweredFactories();
        List<GridCell> unpoweredFactories = context.getUnpoweredFactories();
        
        for (GridCell factory : unpoweredFactories) {
            factory.setStatus(GridCell.CellStatus.SHUTDOWN);
            context.addShutdownFactory(factory);
        }
        
        int baseConsumption = calculateBaseFactoryConsumption(poweredFactories, context);
        int currentFood = context.getCurrentFood();
        int farmOutput = calculateFarmBaseOutput(context);
        int availableFood = currentFood + farmOutput;
        
        if (availableFood >= baseConsumption) {
            for (GridCell factory : poweredFactories) {
                context.addActiveFactory(factory);
            }
        } else {
            for (GridCell factory : poweredFactories) {
                factory.setStatus(GridCell.CellStatus.SHUTDOWN);
                context.addShutdownFactory(factory);
            }
        }
    }
    
    private void step5CalculateCombinationBonuses(TurnCalculationContext context) {
        Map<String, GridCell> cellMap = context.getCellMap();
        
        for (GridCell cell : context.getCells()) {
            if (cell.getType() == GridCell.CellType.FACTORY && 
                cell.getStatus() == GridCell.CellStatus.NORMAL) {
                int adjacentFarmCount = countAdjacentType(cell, GridCell.CellType.FARM, cellMap);
                if (adjacentFarmCount >= FACTORY_FARM_NEIGHBOR_THRESHOLD) {
                    cell.setHasFarmCombinationBonus(true);
                    context.addFactoryFarmBonus(FACTORY_FARM_BONUS_OUTPUT);
                }
            }
        }
        
        for (GridCell cell : context.getCells()) {
            if (cell.getType() == GridCell.CellType.POWER) {
                int adjacentFactoryCount = countAdjacentType(cell, GridCell.CellType.FACTORY, cellMap);
                if (adjacentFactoryCount >= POWER_FACTORY_NEIGHBOR_THRESHOLD) {
                    List<GridCell> adjacentFactories = getAdjacentCells(cell, cellMap).stream()
                            .filter(c -> c.getType() == GridCell.CellType.FACTORY &&
                                    c.getStatus() == GridCell.CellStatus.NORMAL)
                            .toList();
                    for (GridCell factory : adjacentFactories) {
                        int currentReduction = factory.getPowerConsumptionReduction() != null ? 
                                factory.getPowerConsumptionReduction() : 0;
                        factory.setPowerConsumptionReduction(currentReduction + FACTORY_POWER_CONSUMPTION_REDUCTION);
                        context.addFactoryPowerReduction(factory, FACTORY_POWER_CONSUMPTION_REDUCTION);
                    }
                }
            }
        }
    }
    
    private void step6SettleFood(TurnCalculationContext context) {
        int farmBaseOutput = calculateFarmBaseOutput(context);
        int farmClusterBonus = calculateFarmClusterBonuses(context);
        int factoryFarmBonus = context.getFactoryFarmBonusTotal();
        
        int totalFarmOutput = farmBaseOutput + farmClusterBonus + factoryFarmBonus;
        
        int baseFactoryConsumption = calculateBaseFactoryConsumption(context.getActiveFactories(), context);
        int factoryPowerReduction = context.getFactoryPowerReductionTotal();
        int netFactoryConsumption = Math.max(0, baseFactoryConsumption - factoryPowerReduction);
        
        int currentFood = context.getCurrentFood();
        int newFood = currentFood + totalFarmOutput - netFactoryConsumption;
        if (newFood < 0) {
            newFood = 0;
        }
        
        context.setTotalFarmOutput(totalFarmOutput);
        context.setTotalFactoryConsumption(netFactoryConsumption);
        context.setNewFood(newFood);
    }
    
    private int calculateFarmBaseOutput(TurnCalculationContext context) {
        int normalOutput = context.getNormalFarmCount() * FARM_BASE_OUTPUT;
        int enhancedOutput = context.getEnhancedFarmCount() * FARM_BASE_OUTPUT * 2;
        return normalOutput + enhancedOutput;
    }
    
    private int calculateFarmClusterBonuses(TurnCalculationContext context) {
        int totalBonus = 0;
        for (Cluster cluster : context.getClusters()) {
            if (cluster.getType() == GridCell.CellType.FARM) {
                totalBonus += cluster.getTotalBonus();
            }
        }
        return totalBonus;
    }
    
    private int calculateBaseFactoryConsumption(List<GridCell> activeFactories, TurnCalculationContext context) {
        return activeFactories.size() * FACTORY_FOOD_CONSUMPTION;
    }
    
    private void applyClusterSizesToCells(TurnCalculationContext context) {
        for (Cluster cluster : context.getClusters()) {
            int size = cluster.getSize();
            for (GridCell cell : cluster.getCells()) {
                cell.setClusterSize(size);
            }
        }
    }
    
    private String getCellKey(GridCell cell) {
        return cell.getX() + "," + cell.getY();
    }
    
    private boolean hasAdjacentPower(GridCell cell, Map<String, GridCell> cellMap) {
        List<GridCell> adjacentCells = getAdjacentCells(cell, cellMap);
        return adjacentCells.stream()
                .anyMatch(c -> c.getType() == GridCell.CellType.POWER);
    }
    
    private int countAdjacentType(GridCell cell, GridCell.CellType type, Map<String, GridCell> cellMap) {
        List<GridCell> adjacentCells = getAdjacentCells(cell, cellMap);
        return (int) adjacentCells.stream()
                .filter(c -> c.getType() == type)
                .count();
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
    
    private class TurnCalculationContext {
        private final List<GridCell> cells;
        private final Map<String, GridCell> cellMap;
        private final int currentFood;
        
        private List<Cluster> clusters;
        
        private List<GridCell> normalFarms;
        private List<GridCell> enhancedFarms;
        private List<GridCell> poweredFactories;
        private List<GridCell> unpoweredFactories;
        private List<GridCell> activeFactories;
        private List<GridCell> shutdownFactories;
        
        private int factoryFarmBonusTotal;
        private Map<GridCell, Integer> factoryPowerReductions;
        
        private int totalFarmOutput;
        private int totalFactoryConsumption;
        private int newFood;
        
        public TurnCalculationContext(List<GridCell> cells, int currentFood) {
            this.cells = cells;
            this.currentFood = currentFood;
            this.cellMap = new HashMap<>();
            this.clusters = new ArrayList<>();
            this.normalFarms = new ArrayList<>();
            this.enhancedFarms = new ArrayList<>();
            this.poweredFactories = new ArrayList<>();
            this.unpoweredFactories = new ArrayList<>();
            this.activeFactories = new ArrayList<>();
            this.shutdownFactories = new ArrayList<>();
            this.factoryFarmBonusTotal = 0;
            this.factoryPowerReductions = new HashMap<>();
            
            for (GridCell cell : cells) {
                cell.setStatus(GridCell.CellStatus.NORMAL);
                cell.setClusterSize(null);
                cell.setHasFarmCombinationBonus(false);
                cell.setPowerConsumptionReduction(0);
                String key = cell.getX() + "," + cell.getY();
                cellMap.put(key, cell);
            }
        }
        
        public List<GridCell> getCells() {
            return cells;
        }
        
        public Map<String, GridCell> getCellMap() {
            return cellMap;
        }
        
        public int getCurrentFood() {
            return currentFood;
        }
        
        public void addCluster(Cluster cluster) {
            this.clusters.add(cluster);
        }
        
        public List<Cluster> getClusters() {
            return clusters;
        }
        
        public void addNormalFarm(GridCell cell) {
            normalFarms.add(cell);
        }
        
        public void addEnhancedFarm(GridCell cell) {
            enhancedFarms.add(cell);
        }
        
        public int getNormalFarmCount() {
            return normalFarms.size();
        }
        
        public int getEnhancedFarmCount() {
            return enhancedFarms.size();
        }
        
        public void addPoweredFactory(GridCell cell) {
            poweredFactories.add(cell);
        }
        
        public void addUnpoweredFactory(GridCell cell) {
            unpoweredFactories.add(cell);
        }
        
        public List<GridCell> getPoweredFactories() {
            return poweredFactories;
        }
        
        public List<GridCell> getUnpoweredFactories() {
            return unpoweredFactories;
        }
        
        public void addActiveFactory(GridCell cell) {
            activeFactories.add(cell);
        }
        
        public void addShutdownFactory(GridCell cell) {
            shutdownFactories.add(cell);
        }
        
        public List<GridCell> getActiveFactories() {
            return activeFactories;
        }
        
        public int getActiveFactoryCount() {
            return activeFactories.size();
        }
        
        public int getShutdownFactoryCount() {
            return shutdownFactories.size();
        }
        
        public List<String> getShutdownFactoryPositions() {
            List<String> positions = new ArrayList<>();
            for (GridCell factory : shutdownFactories) {
                positions.add(String.format("(%d,%d)", factory.getX(), factory.getY()));
            }
            return positions;
        }
        
        public void addFactoryFarmBonus(int bonus) {
            this.factoryFarmBonusTotal += bonus;
        }
        
        public int getFactoryFarmBonusTotal() {
            return factoryFarmBonusTotal;
        }
        
        public void addFactoryPowerReduction(GridCell factory, int reduction) {
            int currentReduction = factoryPowerReductions.getOrDefault(factory, 0);
            factoryPowerReductions.put(factory, currentReduction + reduction);
        }
        
        public int getFactoryPowerReductionTotal() {
            return factoryPowerReductions.values().stream()
                    .mapToInt(Integer::intValue)
                    .sum();
        }
        
        public int getTotalFarmOutput() {
            return totalFarmOutput;
        }
        
        public void setTotalFarmOutput(int totalFarmOutput) {
            this.totalFarmOutput = totalFarmOutput;
        }
        
        public int getTotalFactoryConsumption() {
            return totalFactoryConsumption;
        }
        
        public void setTotalFactoryConsumption(int totalFactoryConsumption) {
            this.totalFactoryConsumption = totalFactoryConsumption;
        }
        
        public int getNewFood() {
            return newFood;
        }
        
        public void setNewFood(int newFood) {
            this.newFood = newFood;
        }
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
