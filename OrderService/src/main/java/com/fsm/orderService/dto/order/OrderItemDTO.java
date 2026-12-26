package com.fsm.orderService.dto.order;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemDTO {
    private String figureId;

    private String figureName;

    private Integer quantity;

    private BigDecimal unitPrice;
}
