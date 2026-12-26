package com.fsm.orderService.controller;

import com.fsm.orderService.dto.ApiResponse;
import com.fsm.orderService.dto.cart.CartDTO;
import com.fsm.orderService.dto.cart.CartItemRequest;
import com.fsm.orderService.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cart")
public class CartController {
    private final CartService cartService;

    @PostMapping("/items")
    public ResponseEntity<ApiResponse<CartDTO>> addFigureToCart(
            @Valid @RequestBody CartItemRequest cartItemRequest,
            @RequestParam String userId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        cartService.addProductToCart(userId, cartItemRequest),
                        "Add Figure to Cart Successfully",
                        HttpStatus.OK.value()
                )
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CartDTO>> getCart(
            @RequestParam String userId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        cartService.displayCart(userId),
                        "Get Cart Successfully",
                        HttpStatus.OK.value()
                )
        );
    }

    @PutMapping("/items/{figureId}")
    public ResponseEntity<ApiResponse<CartDTO>> updateCart(
            @RequestParam String userId,
            @PathVariable String figureId,
            @RequestParam Integer newQuantity
    ){
        return ResponseEntity.ok(
                ApiResponse.success(
                        cartService.updateFigureQuantity(userId, figureId, newQuantity),
                        "Update Figure Quantity Successfully",
                        HttpStatus.OK.value()
                )
        );
    }

    @DeleteMapping("/items/{figureId}")
    public ResponseEntity<ApiResponse<CartDTO>> deleteFigureFromCart(
            @RequestParam String userId,
            @PathVariable String figureId
    ){
        return ResponseEntity.ok(
                ApiResponse.success(
                        cartService.removeProductFromCart(userId, figureId),
                        "Remove Figure from Cart Successfully",
                        HttpStatus.OK.value()
                )
        );
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> deleteCart(
            @RequestParam String userId
    ) {
        cartService.removeCart(userId);
        return ResponseEntity.ok(
                ApiResponse.success(
                        null,
                        "Clear Cart Successfully",
                        HttpStatus.OK.value()
                )
        );
    }
}
