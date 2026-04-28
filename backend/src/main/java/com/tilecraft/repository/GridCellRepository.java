package com.tilecraft.repository;

import com.tilecraft.entity.GridCell;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GridCellRepository extends JpaRepository<GridCell, Long> {
    
    List<GridCell> findByUserId(Long userId);
    
    Optional<GridCell> findByUserIdAndXAndY(Long userId, Integer x, Integer y);
    
    void deleteByUserId(Long userId);
}
