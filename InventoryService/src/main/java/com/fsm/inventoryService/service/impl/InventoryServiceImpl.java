package com.fsm.inventoryService.service.impl;

import com.fsm.inventoryService.dto.figure.FigureDTO;
import com.fsm.inventoryService.dto.stockHistory.StockHistoryRequest;
import com.fsm.inventoryService.dto.stockHistory.StockHistoryResponse;
import com.fsm.inventoryService.entity.Figure;
import com.fsm.inventoryService.entity.StockHistory;
import com.fsm.inventoryService.entity.StockType;
import com.fsm.inventoryService.exception.InsufficientStockException;
import com.fsm.inventoryService.exception.ResourceNotFoundException;
import com.fsm.inventoryService.repository.FigureRepository;
import com.fsm.inventoryService.repository.StockHistoryRepository;
import com.fsm.inventoryService.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final StockHistoryRepository stockHistoryRepository;
    private final FigureRepository figureRepository;
    private final MongoTemplate mongoTemplate;

    @Override
    public StockHistoryResponse importStock(StockHistoryRequest stockHistoryRequest) {
        String figureId = stockHistoryRequest.getFigureId();
        List<Figure> allFigures = figureRepository.findAll();

        Figure byQuery = mongoTemplate.findOne(
                Query.query(Criteria.where("_id").is(figureId)), Figure.class);
        log.info("byQuery={}", byQuery);
        Figure figure = figureRepository.findById(figureId)
                .orElseThrow(() -> new ResourceNotFoundException("Figure not found: " + figureId));

        if(!figure.isActive()){
            throw new IllegalArgumentException("Figure is not active");
        }

        Integer oldQuantity = figure.getQuantity();
        Integer newQuantity = stockHistoryRequest.getQuantity() + figure.getQuantity();
        figure.setQuantity(newQuantity);
        figureRepository.save(figure);

        StockHistory stockHistory = new StockHistory();
        stockHistory.setFigureId(figure.getId());
        stockHistory.setType(StockType.IMPORT);
        stockHistory.setQuantity(stockHistoryRequest.getQuantity());
        stockHistory.setBeforeQuantity(oldQuantity);
        stockHistory.setAfterQuantity(newQuantity);
        stockHistory.setNote(stockHistoryRequest.getNote());
        stockHistory.setCreatedAt(LocalDateTime.now());
        stockHistoryRepository.save(stockHistory);

        return mapStockHistoryToResponse(stockHistory);
    }

    @Override
    public StockHistoryResponse exportStock(StockHistoryRequest stockHistoryRequest) {
        Figure figure = figureRepository.findById(stockHistoryRequest.getFigureId())
                .orElseThrow(() -> new ResourceNotFoundException("Figure not found"));
        if(!figure.isActive()){
            throw new IllegalArgumentException("Figure is not active");
        }
        if (figure.getQuantity() < stockHistoryRequest.getQuantity()) {
            throw new InsufficientStockException(
                    "Quantity not enough, required stock: " + stockHistoryRequest.getQuantity() + "; current stock: " + figure.getQuantity());
        }

        Integer oldQuantity = figure.getQuantity();
        Integer newQuantity = figure.getQuantity() - stockHistoryRequest.getQuantity();
        figure.setQuantity(newQuantity);
        figureRepository.save(figure);

        StockHistory stockHistory = new StockHistory();
        stockHistory.setFigureId(figure.getId());
        stockHistory.setType(StockType.EXPORT);
        stockHistory.setQuantity(stockHistoryRequest.getQuantity());
        stockHistory.setBeforeQuantity(oldQuantity);
        stockHistory.setAfterQuantity(newQuantity);
        stockHistory.setNote(stockHistoryRequest.getNote());
        stockHistory.setCreatedAt(LocalDateTime.now());
        stockHistoryRepository.save(stockHistory);

        return mapStockHistoryToResponse(stockHistory);
    }

    @Override
    public FigureDTO getStock(String figureId) {
        Figure figure = figureRepository.findById(figureId)
                .orElseThrow(() -> new ResourceNotFoundException("Figure not found"));
        return mapFigureToDTO(figure);
    }

    @Override
    public Page<StockHistoryResponse> showStockHistory(String figureId, Pageable pageable) {
        if (!figureRepository.existsById(figureId)) {
            throw new ResourceNotFoundException("Invalid figure id");
        }
        Page<StockHistory> stockHistories = stockHistoryRepository.findByFigureIdOrderByCreatedAtDesc(figureId, pageable);
        return stockHistories.map(this::mapStockHistoryToResponse);
    }

    @Override
    public List<FigureDTO> getLowStock(Integer threshold) {
        if (threshold == null || threshold < 0) {
            throw new IllegalArgumentException("Threshold must be greater than or equal to 0");
        }
        List<Figure> figures = figureRepository.findByQuantityLessThanEqual(threshold);
        return figures.stream().map(this::mapFigureToDTO).toList();
    }

    private FigureDTO mapFigureToDTO(Figure figure) {
        return FigureDTO
                .builder()
                .id(figure.getId())
                .name(figure.getName())
                .price(figure.getPrice())
                .quantity(figure.getQuantity())
                .active(figure.isActive())
                .build();
    }

    private StockHistoryResponse mapStockHistoryToResponse(StockHistory stockHistory) {
        return StockHistoryResponse
                .builder()
                .id(stockHistory.getId())
                .figureId(stockHistory.getFigureId())
                .type(stockHistory.getType())
                .quantity(stockHistory.getQuantity())
                .beforeQuantity(stockHistory.getBeforeQuantity())
                .afterQuantity(stockHistory.getAfterQuantity())
                .note(stockHistory.getNote())
                .createdAt(stockHistory.getCreatedAt())
                .build();
    }
}
