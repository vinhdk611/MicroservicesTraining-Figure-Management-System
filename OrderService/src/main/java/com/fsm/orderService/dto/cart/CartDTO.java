package com.fsm.orderService.dto.cart;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartDTO {
    private String id;

    private String userId;

    private List<CartItemResponse> items;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
