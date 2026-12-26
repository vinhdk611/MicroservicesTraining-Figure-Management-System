package com.fsm.orderService.entity;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {

    private String figureId;

    private String figureName;

    private Integer quantity;

    private BigDecimal unitPrice;
}
