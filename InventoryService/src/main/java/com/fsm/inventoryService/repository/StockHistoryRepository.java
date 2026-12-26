package com.fsm.inventoryService.repository;

import com.fsm.inventoryService.entity.StockHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StockHistoryRepository extends MongoRepository<StockHistory,String> {
    Page<StockHistory> findByFigureIdOrderByCreatedAtDesc(String stockId, Pageable pageable);
}
