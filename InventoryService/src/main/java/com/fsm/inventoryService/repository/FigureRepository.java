package com.fsm.inventoryService.repository;


import com.fsm.inventoryService.entity.Figure;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FigureRepository extends MongoRepository<Figure,String> {
    List<Figure> findByQuantityLessThanEqual(Integer quantity);
}
