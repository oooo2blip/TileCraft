package com.tilecraft.controller;

import com.tilecraft.dto.PlaceCellRequest;
import com.tilecraft.entity.GridCell;
import com.tilecraft.service.GridService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/grid")
@CrossOrigin(origins = "http://localhost:5173")
public class GridController {
    
    @Autowired
    private GridService gridService;
    
    @GetMapping
    public ResponseEntity<?> getGrid() {
        try {
            Long userId = getCurrentUserId();
            List<GridCell> grid = gridService.getUserGrid(userId);
            return ResponseEntity.ok(grid);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping("/place")
    public ResponseEntity<?> placeCell(@Valid @RequestBody PlaceCellRequest request) {
        try {
            Long userId = getCurrentUserId();
            List<GridCell> grid = gridService.placeCell(userId, request);
            return ResponseEntity.ok(grid);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/clear/{x}/{y}")
    public ResponseEntity<?> clearCell(@PathVariable Integer x, @PathVariable Integer y) {
        try {
            Long userId = getCurrentUserId();
            List<GridCell> grid = gridService.clearCell(userId, x, y);
            return ResponseEntity.ok(grid);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getCredentials() instanceof Long) {
            return (Long) authentication.getCredentials();
        }
        throw new RuntimeException("用户未登录");
    }
}
