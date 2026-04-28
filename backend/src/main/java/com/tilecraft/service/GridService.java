package com.tilecraft.service;

import com.tilecraft.dto.PlaceCellRequest;
import com.tilecraft.entity.GridCell;
import com.tilecraft.repository.GridCellRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class GridService {
    
    public static final int GRID_SIZE = 20;
    
    @Autowired
    private GridCellRepository gridCellRepository;
    
    @Autowired
    private RuleService ruleService;
    
    public List<GridCell> getUserGrid(Long userId) {
        List<GridCell> cells = gridCellRepository.findByUserId(userId);
        
        if (cells.isEmpty()) {
            initializeGrid(userId);
            cells = gridCellRepository.findByUserId(userId);
        }
        
        return cells;
    }
    
    @Transactional
    public void initializeGrid(Long userId) {
        for (int x = 0; x < GRID_SIZE; x++) {
            for (int y = 0; y < GRID_SIZE; y++) {
                GridCell cell = new GridCell(userId, x, y);
                gridCellRepository.save(cell);
            }
        }
    }
    
    @Transactional
    public List<GridCell> placeCell(Long userId, PlaceCellRequest request) {
        Optional<GridCell> cellOpt = gridCellRepository.findByUserIdAndXAndY(userId, request.getX(), request.getY());
        
        if (cellOpt.isEmpty()) {
            throw new RuntimeException("格子不存在");
        }
        
        GridCell cell = cellOpt.get();
        
        if (request.getType().equalsIgnoreCase("EMPTY")) {
            cell.setType(GridCell.CellType.EMPTY);
        } else {
            try {
                GridCell.CellType newType = GridCell.CellType.valueOf(request.getType().toUpperCase());
                cell.setType(newType);
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("无效的格子类型: " + request.getType());
            }
        }
        
        gridCellRepository.save(cell);
        
        return ruleService.applyRules(userId);
    }
    
    @Transactional
    public List<GridCell> clearCell(Long userId, Integer x, Integer y) {
        Optional<GridCell> cellOpt = gridCellRepository.findByUserIdAndXAndY(userId, x, y);
        
        if (cellOpt.isEmpty()) {
            throw new RuntimeException("格子不存在");
        }
        
        GridCell cell = cellOpt.get();
        cell.setType(GridCell.CellType.EMPTY);
        gridCellRepository.save(cell);
        
        return ruleService.applyRules(userId);
    }
}
