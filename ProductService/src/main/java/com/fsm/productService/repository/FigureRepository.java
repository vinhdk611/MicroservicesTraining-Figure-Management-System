package com.fsm.productService.repository;

import com.fsm.productService.entity.Figure;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FigureRepository extends MongoRepository<Figure,String> {

    Page<Figure> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
