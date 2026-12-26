package com.fsm.inventoryService.dto.stockHistory;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fsm.inventoryService.entity.StockType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockHistoryResponse {
    private String id;
    private String figureId;
    private StockType type;
    private Integer quantity;
    private Integer beforeQuantity;
    private Integer afterQuantity;
    private String note;
    @Builder.Default
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt = LocalDateTime.now();
}
