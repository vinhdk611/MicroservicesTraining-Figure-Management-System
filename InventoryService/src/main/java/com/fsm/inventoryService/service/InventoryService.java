package com.fsm.inventoryService.service;

import com.fsm.inventoryService.dto.figure.FigureDTO;
import com.fsm.inventoryService.dto.stockHistory.StockHistoryRequest;
import com.fsm.inventoryService.dto.stockHistory.StockHistoryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface InventoryService {
    StockHistoryResponse importStock(StockHistoryRequest stockHistoryRequest);

    StockHistoryResponse exportStock(StockHistoryRequest stockHistoryRequest);

    FigureDTO getStock(String figureId);

    Page<StockHistoryResponse> showStockHistory(String figureId, Pageable pageable);

    List<FigureDTO> getLowStock(Integer threshold);
}
