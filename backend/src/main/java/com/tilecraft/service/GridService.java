package com.tilecraft.service;

import com.tilecraft.dto.GridResponse;
import com.tilecraft.dto.PlaceCellRequest;
import com.tilecraft.dto.TurnAdvanceResult;
import com.tilecraft.dto.TurnPreview;
import com.tilecraft.entity.GridCell;
import com.tilecraft.entity.User;
import com.tilecraft.repository.GridCellRepository;
import com.tilecraft.repository.UserRepository;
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
    private UserRepository userRepository;
    
    @Autowired
    private RuleService ruleService;
    
    public GridResponse getUserGrid(Long userId) {
        List<GridCell> cells = gridCellRepository.findByUserId(userId);
        
        if (cells.isEmpty()) {
            initializeGrid(userId);
            cells = gridCellRepository.findByUserId(userId);
        }
        
        ruleService.updateCellStatuses(cells);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        return new GridResponse(cells, user.getFood(), user.getTurn());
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
    public GridResponse placeCell(Long userId, PlaceCellRequest request) {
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
        
        List<GridCell> cells = gridCellRepository.findByUserId(userId);
        ruleService.updateCellStatuses(cells);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        return new GridResponse(cells, user.getFood(), user.getTurn());
    }
    
    @Transactional
    public GridResponse clearCell(Long userId, Integer x, Integer y) {
        Optional<GridCell> cellOpt = gridCellRepository.findByUserIdAndXAndY(userId, x, y);
        
        if (cellOpt.isEmpty()) {
            throw new RuntimeException("格子不存在");
        }
        
        GridCell cell = cellOpt.get();
        cell.setType(GridCell.CellType.EMPTY);
        gridCellRepository.save(cell);
        
        List<GridCell> cells = gridCellRepository.findByUserId(userId);
        ruleService.updateCellStatuses(cells);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        return new GridResponse(cells, user.getFood(), user.getTurn());
    }
    
    @Transactional
    public TurnAdvanceResult advanceTurn(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        int oldTurn = user.getTurn();
        int oldFood = user.getFood();
        
        RuleService.TurnCalculationResult result = ruleService.advanceTurn(userId, user.getFood());
        
        user.setFood(result.getNewFood());
        user.setTurn(user.getTurn() + 1);
        userRepository.save(user);
        
        TurnAdvanceResult advanceResult = new TurnAdvanceResult();
        advanceResult.setCells(result.getCells());
        advanceResult.setFood(user.getFood());
        advanceResult.setTurn(user.getTurn());
        advanceResult.setOldTurn(oldTurn);
        advanceResult.setNewTurn(user.getTurn());
        advanceResult.setOldFood(oldFood);
        advanceResult.setNewFood(user.getFood());
        advanceResult.setFarmOutput(result.getFarmOutput());
        advanceResult.setFactoryConsumption(result.getFactoryConsumption());
        advanceResult.setShutdownFactories(result.getShutdownFactoryPositions());
        
        return advanceResult;
    }
    
    public TurnPreview getTurnPreview(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        return ruleService.calculatePreview(userId, user.getFood());
    }
}
