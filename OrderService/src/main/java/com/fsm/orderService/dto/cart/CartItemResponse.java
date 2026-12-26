package com.fsm.orderService.dto.cart;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItemResponse {

    private String figureId;

    private Integer quantity;
}
