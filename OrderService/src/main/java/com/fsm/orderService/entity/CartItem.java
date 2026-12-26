package com.fsm.orderService.entity;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItem {
    private String figureId;

    private Integer quantity;
}
