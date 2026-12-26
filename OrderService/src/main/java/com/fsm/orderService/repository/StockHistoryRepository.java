package com.fsm.orderService.repository;

import com.fsm.orderService.entity.StockHistory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StockHistoryRepository extends MongoRepository<StockHistory,String> {
}
