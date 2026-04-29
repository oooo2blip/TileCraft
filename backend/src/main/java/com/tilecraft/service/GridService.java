package com.tilecraft.service;

import com.tilecraft.dto.GridResponse;
import com.tilecraft.dto.PlaceCellRequest;
import com.tilecraft.dto.TurnAdvanceResult;
import com.tilecraft.dto.TurnPreview;
import com.tilecraft.entity.GridCell;
import com.tilecraft.entity.User;
import com.tilecraft.entity.User.GameStatus;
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
    
    private static final int FARM_PLACE_COST = 10;
    private static final int POWER_PLACE_COST = 20;
    private static final int FACTORY_PLACE_COST = 15;
    
    private static final double REMOVE_REFUND_RATE = 0.5;
    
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
        
        return new GridResponse(cells, user.getFood(), user.getTurn(), user.getMaxTurn(), 
                user.getTargetFood(), user.getStatus().name());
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
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        if (user.getStatus() != GameStatus.PLAYING) {
            throw new RuntimeException("游戏已结束，无法操作");
        }
        
        Optional<GridCell> cellOpt = gridCellRepository.findByUserIdAndXAndY(userId, request.getX(), request.getY());
        
        if (cellOpt.isEmpty()) {
            throw new RuntimeException("格子不存在");
        }
        
        GridCell cell = cellOpt.get();
        GridCell.CellType oldType = cell.getType();
        
        GridCell.CellType newType;
        if (request.getType().equalsIgnoreCase("EMPTY")) {
            newType = GridCell.CellType.EMPTY;
        } else {
            try {
                newType = GridCell.CellType.valueOf(request.getType().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("无效的格子类型: " + request.getType());
            }
        }
        
        if (oldType == newType) {
            return getUserGrid(userId);
        }
        
        int cost = 0;
        int refund = 0;
        
        if (oldType != GridCell.CellType.EMPTY) {
            refund = (int) (getPlaceCost(oldType) * REMOVE_REFUND_RATE);
        }
        
        if (newType != GridCell.CellType.EMPTY) {
            cost = getPlaceCost(newType);
        }
        
        int netCost = cost - refund;
        if (netCost > 0 && user.getFood() < netCost) {
            throw new RuntimeException(String.format("食物不足！需要 %d 食物，当前只有 %d 食物", netCost, user.getFood()));
        }
        
        user.setFood(user.getFood() - netCost);
        userRepository.save(user);
        
        cell.setType(newType);
        gridCellRepository.save(cell);
        
        List<GridCell> cells = gridCellRepository.findByUserId(userId);
        ruleService.updateCellStatuses(cells);
        
        return new GridResponse(cells, user.getFood(), user.getTurn(), user.getMaxTurn(), 
                user.getTargetFood(), user.getStatus().name());
    }
    
    private int getPlaceCost(GridCell.CellType type) {
        switch (type) {
            case FARM:
                return FARM_PLACE_COST;
            case POWER:
                return POWER_PLACE_COST;
            case FACTORY:
                return FACTORY_PLACE_COST;
            default:
                return 0;
        }
    }
    
    @Transactional
    public GridResponse clearCell(Long userId, Integer x, Integer y) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        if (user.getStatus() != GameStatus.PLAYING) {
            throw new RuntimeException("游戏已结束，无法操作");
        }
        
        Optional<GridCell> cellOpt = gridCellRepository.findByUserIdAndXAndY(userId, x, y);
        
        if (cellOpt.isEmpty()) {
            throw new RuntimeException("格子不存在");
        }
        
        GridCell cell = cellOpt.get();
        GridCell.CellType oldType = cell.getType();
        
        if (oldType == GridCell.CellType.EMPTY) {
            return getUserGrid(userId);
        }
        
        int refund = (int) (getPlaceCost(oldType) * REMOVE_REFUND_RATE);
        if (refund > 0) {
            user.setFood(user.getFood() + refund);
            userRepository.save(user);
        }
        
        cell.setType(GridCell.CellType.EMPTY);
        gridCellRepository.save(cell);
        
        List<GridCell> cells = gridCellRepository.findByUserId(userId);
        ruleService.updateCellStatuses(cells);
        
        return new GridResponse(cells, user.getFood(), user.getTurn(), user.getMaxTurn(), 
                user.getTargetFood(), user.getStatus().name());
    }
    
    @Transactional
    public TurnAdvanceResult advanceTurn(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        if (user.getStatus() != GameStatus.PLAYING) {
            throw new RuntimeException("游戏已结束，无法推进回合");
        }
        
        int oldTurn = user.getTurn();
        int oldFood = user.getFood();
        
        RuleService.TurnCalculationResult result = ruleService.advanceTurn(userId, user.getFood());
        
        user.setFood(result.getNewFood());
        user.setTurn(user.getTurn() + 1);
        
        checkGameStatus(user);
        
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
        
        advanceResult.setMaxTurn(user.getMaxTurn());
        advanceResult.setTargetFood(user.getTargetFood());
        advanceResult.setStatus(user.getStatus().name());
        advanceResult.setIsWin(user.getStatus() == GameStatus.WIN);
        advanceResult.setIsLose(user.getStatus() == GameStatus.LOSE);
        
        return advanceResult;
    }
    
    private void checkGameStatus(User user) {
        if (user.getStatus() != GameStatus.PLAYING) {
            return;
        }
        
        if (user.getFood() >= user.getTargetFood()) {
            user.setStatus(GameStatus.WIN);
            return;
        }
        
        if (user.getTurn() > user.getMaxTurn()) {
            user.setTurn(user.getMaxTurn());
            user.setStatus(GameStatus.LOSE);
        }
    }
    
    @Transactional
    public GridResponse resetGame(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        user.setFood(150);
        user.setTurn(1);
        user.setStatus(GameStatus.PLAYING);
        userRepository.save(user);
        
        List<GridCell> cells = gridCellRepository.findByUserId(userId);
        for (GridCell cell : cells) {
            cell.setType(GridCell.CellType.EMPTY);
            gridCellRepository.save(cell);
        }
        
        cells = gridCellRepository.findByUserId(userId);
        ruleService.updateCellStatuses(cells);
        
        return new GridResponse(cells, user.getFood(), user.getTurn(), user.getMaxTurn(), 
                user.getTargetFood(), user.getStatus().name());
    }
    
    public TurnPreview getTurnPreview(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        return ruleService.calculatePreview(userId, user.getFood());
    }
}
