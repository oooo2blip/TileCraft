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
    
    @Autowired
    private GridCellRepository gridCellRepository;
    
    @Transactional
    public List<GridCell> applyRules(Long userId) {
        List<GridCell> cells = gridCellRepository.findByUserId(userId);
        
        Map<String, GridCell> cellMap = new HashMap<>();
        for (GridCell cell : cells) {
            cell.setStatus(GridCell.CellStatus.NORMAL);
            String key = cell.getX() + "," + cell.getY();
            cellMap.put(key, cell);
        }
        
        applyFactoryConsumeRule(cells, cellMap);
        
        cells = gridCellRepository.findByUserId(userId);
        cellMap.clear();
        for (GridCell cell : cells) {
            cell.setStatus(GridCell.CellStatus.NORMAL);
            String key = cell.getX() + "," + cell.getY();
            cellMap.put(key, cell);
        }
        
        applyStatusRules(cells, cellMap);
        
        return cells;
    }
    
    private void applyFactoryConsumeRule(List<GridCell> cells, Map<String, GridCell> cellMap) {
        List<GridCell> factories = cells.stream()
                .filter(c -> c.getType() == GridCell.CellType.FACTORY)
                .toList();
        
        for (GridCell factory : factories) {
            List<GridCell> adjacentFarms = getAdjacentCells(factory, cellMap).stream()
                    .filter(c -> c.getType() == GridCell.CellType.FARM)
                    .toList();
            
            if (!adjacentFarms.isEmpty()) {
                GridCell farmToConsume = adjacentFarms.get(0);
                farmToConsume.setType(GridCell.CellType.EMPTY);
                gridCellRepository.save(farmToConsume);
            }
        }
    }
    
    private void applyStatusRules(List<GridCell> cells, Map<String, GridCell> cellMap) {
        for (GridCell cell : cells) {
            if (cell.getType() == GridCell.CellType.FARM) {
                boolean hasAdjacentPower = getAdjacentCells(cell, cellMap).stream()
                        .anyMatch(c -> c.getType() == GridCell.CellType.POWER);
                
                if (hasAdjacentPower) {
                    cell.setStatus(GridCell.CellStatus.ENHANCED);
                }
            }
            
            if (cell.getType() == GridCell.CellType.FACTORY) {
                boolean hasAdjacentPower = getAdjacentCells(cell, cellMap).stream()
                        .anyMatch(c -> c.getType() == GridCell.CellType.POWER);
                
                if (!hasAdjacentPower) {
                    cell.setStatus(GridCell.CellStatus.SHUTDOWN);
                }
            }
        }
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
}
