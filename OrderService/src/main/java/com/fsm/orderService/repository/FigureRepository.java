package com.fsm.orderService.repository;


import com.fsm.orderService.entity.Figure;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FigureRepository extends MongoRepository<Figure,String> {
}
