package com.fsm.orderService.service;

import com.fsm.orderService.dto.cart.CartItemRequest;
import com.fsm.orderService.dto.cart.CartDTO;

public interface CartService {
    CartDTO addProductToCart(String userId, CartItemRequest cartItemRequest);

    CartDTO displayCart(String userId);

    CartDTO updateFigureQuantity(String userId, String figureId, Integer newQuantity);

    CartDTO removeProductFromCart(String userId, String figureId);

    void removeCart(String userId);

}
