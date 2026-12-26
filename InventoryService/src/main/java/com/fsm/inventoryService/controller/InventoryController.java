package com.fsm.inventoryService.controller;

import com.fsm.inventoryService.dto.ApiResponse;
import com.fsm.inventoryService.dto.PageResponse;
import com.fsm.inventoryService.dto.figure.FigureDTO;
import com.fsm.inventoryService.dto.stockHistory.StockHistoryRequest;
import com.fsm.inventoryService.dto.stockHistory.StockHistoryResponse;
import com.fsm.inventoryService.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/import")
    public ResponseEntity<ApiResponse<StockHistoryResponse>> importInventory(
            @Valid @RequestBody StockHistoryRequest stockHistoryRequest) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        inventoryService.importStock(stockHistoryRequest),
                        "Import Successfully",
                        HttpStatus.OK.value()
                        )
        );
    }

    @PostMapping("/export")
    public ResponseEntity<ApiResponse<StockHistoryResponse>> exportInventory(
            @Valid @RequestBody StockHistoryRequest stockHistoryRequest) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        inventoryService.exportStock(stockHistoryRequest),
                        "Export Successfully",
                        HttpStatus.OK.value()
                )
        );
    }

    @GetMapping("/{figureId}")
    public ResponseEntity<ApiResponse<FigureDTO>> getStock(
            @PathVariable String figureId
    ){
        return ResponseEntity.ok(
                ApiResponse.success(
                        inventoryService.getStock(figureId),
                        "Found Figure with Id: " + figureId,
                        HttpStatus.OK.value()
                )
        );
    }

    @GetMapping("/history/{figureId}")
    public ResponseEntity<ApiResponse<PageResponse<StockHistoryResponse>>> getStockHistory(
            @PathVariable String figureId,
            Pageable pageable
    ){
        return ResponseEntity.ok(
                ApiResponse.success(
                        PageResponse.from(inventoryService.showStockHistory(figureId, pageable)),
                        "Found Stock Histories from Figure with Id: " + figureId,
                        HttpStatus.OK.value()
                )
        );
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<FigureDTO>>> getLowStockFigures(
            @RequestParam(defaultValue = "5") Integer threshold
    ){
        return ResponseEntity.ok(
                ApiResponse.success(
                        inventoryService.getLowStock(threshold),
                        "Figures that have quantity below " + threshold,
                        HttpStatus.OK.value()
                )
        );
    }
}
