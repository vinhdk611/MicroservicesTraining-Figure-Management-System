package com.fsm.inventoryService.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document("stock_histories")
public class StockHistory {
    @Id
    private String id;
    private String figureId;
    private StockType type;
    private Integer quantity;
    private Integer beforeQuantity;
    private Integer afterQuantity;
    private String note;
    private LocalDateTime createdAt = LocalDateTime.now();
}

