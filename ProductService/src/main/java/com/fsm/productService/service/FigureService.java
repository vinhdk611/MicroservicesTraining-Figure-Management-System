package com.fsm.productService.service;

import com.fsm.productService.dto.FigureRequest;
import com.fsm.productService.dto.FigureResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface FigureService {
    Page<FigureResponse> findAll(Pageable pageable);

    FigureResponse findById(String id);

    FigureResponse create(FigureRequest figureRequest);

    FigureResponse update(String id, FigureRequest figureRequest);

    void delete(String id);

    List<FigureResponse> findAllDebug();

    Page<FigureResponse> searchByName(String name, Pageable pageable);


}
