package com.tilecraft.controller;

import com.tilecraft.dto.GridResponse;
import com.tilecraft.dto.PlaceCellRequest;
import com.tilecraft.dto.TurnAdvanceResult;
import com.tilecraft.dto.TurnPreview;
import com.tilecraft.service.GridService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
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
            GridResponse response = gridService.getUserGrid(userId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/preview")
    public ResponseEntity<?> getTurnPreview() {
        try {
            Long userId = getCurrentUserId();
            TurnPreview preview = gridService.getTurnPreview(userId);
            return ResponseEntity.ok(preview);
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
            GridResponse response = gridService.placeCell(userId, request);
            return ResponseEntity.ok(response);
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
            GridResponse response = gridService.clearCell(userId, x, y);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping("/advance-turn")
    public ResponseEntity<?> advanceTurn() {
        try {
            Long userId = getCurrentUserId();
            TurnAdvanceResult result = gridService.advanceTurn(userId);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping("/reset")
    public ResponseEntity<?> resetGame() {
        try {
            Long userId = getCurrentUserId();
            GridResponse response = gridService.resetGame(userId);
            return ResponseEntity.ok(response);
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
