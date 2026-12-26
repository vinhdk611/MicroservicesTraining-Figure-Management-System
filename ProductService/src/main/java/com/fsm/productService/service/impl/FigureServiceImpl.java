package com.fsm.productService.service.impl;

import com.fsm.productService.dto.FigureRequest;
import com.fsm.productService.dto.FigureResponse;
import com.fsm.productService.entity.Figure;
import com.fsm.productService.exception.ResourceNotFoundException;
import com.fsm.productService.repository.FigureRepository;
import com.fsm.productService.service.FigureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FigureServiceImpl implements FigureService {

    @Autowired
    private FigureRepository figureRepository;

    @Override
    public Page<FigureResponse> findAll(Pageable pageable) {
        Page<Figure> figures = figureRepository.findAll(pageable);
        return figures.map(this::mapEntityToResponse);
    }

    @Override
    public FigureResponse findById(String id) {
        Figure figure = figureRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Figure with id " + id + " not found")
        );
        return mapEntityToResponse(figure);
    }

    @Override
    public FigureResponse create(FigureRequest figureRequest) {
        Figure newFigure = mapRequestToEntity(new Figure(), figureRequest);
        newFigure.setActive(true);
        return mapEntityToResponse(figureRepository.save(newFigure));
    }

    @Override
    public FigureResponse update(String id, FigureRequest figureRequest) {
        Figure figure = figureRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Figure not found with id " + id)
        );
        Figure updateFigure = mapRequestToEntity(figure, figureRequest);
        return mapEntityToResponse(figureRepository.save(updateFigure));
    }

    @Override
    public void delete(String id) {
        if(figureRepository.existsById(id)){
            figureRepository.deleteById(id);
        }
        else throw  new ResourceNotFoundException("Figure not found with id " + id);
    }

    @Override
    public List<FigureResponse> findAllDebug() {
        List<Figure> figures = figureRepository.findAll();

        return figures.stream().map(this::mapEntityToResponse).toList();
    }

    @Override
    public Page<FigureResponse> searchByName(String name, Pageable pageable) {
        Page<Figure> figures = figureRepository.findByNameContainingIgnoreCase(name, pageable);
        return figures.map(this::mapEntityToResponse);
    }

    private FigureResponse mapEntityToResponse(Figure figure) {
        return FigureResponse
                .builder()
                .id(figure.getId())
                .name(figure.getName())
                .series(figure.getSeries())
                .manufacturer(figure.getManufacturer())
                .scale(figure.getScale())
                .price(figure.getPrice())
                .quantity(figure.getQuantity())
                .categoryId(figure.getCategoryId())
                .active(figure.isActive())
                .build();
    }

    private Figure mapRequestToEntity(Figure figure, FigureRequest request) {
        figure.setName(request.getName());
        figure.setSeries(request.getSeries());
        figure.setManufacturer(request.getManufacturer());
        figure.setScale(request.getScale());
        figure.setPrice(request.getPrice());
        figure.setQuantity(request.getQuantity());
        figure.setCategoryId(request.getCategoryId());

        return figure;
    }


}
