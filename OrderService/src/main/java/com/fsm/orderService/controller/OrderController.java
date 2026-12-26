package com.fsm.orderService.controller;

import com.fsm.orderService.dto.ApiResponse;
import com.fsm.orderService.dto.order.OrderDTO;
import com.fsm.orderService.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    @PostMapping("/checkout")
    public ResponseEntity<ApiResponse<OrderDTO>> checkout(
            @RequestParam String userId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        orderService.checkout(userId),
                        "Checkout Successfully",
                        HttpStatus.OK.value()
                )
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderDTO>>> getAllOrders(
            @RequestParam String userId
    ){
        return ResponseEntity.ok(
                ApiResponse.success(
                        orderService.getOrders(userId),
                        "Get Orders Successfully",
                        HttpStatus.OK.value()
                )
        );
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<OrderDTO>> getOrderDetail(
            @PathVariable String orderId,
            @RequestParam String userId
    ){
        return ResponseEntity.ok(
                ApiResponse.success(
                        orderService.getOrderDetail(orderId, userId),
                        "Get Order Detail Successfully",
                        HttpStatus.OK.value()
                )
        );
    }

    @PatchMapping("/{orderId}/cancel")
    public ResponseEntity<ApiResponse<OrderDTO>> cancelOrder(
            @PathVariable String orderId,
            @RequestParam String userId
    ){
        return ResponseEntity.ok(
                ApiResponse.success(
                        orderService.cancelOrder(orderId, userId),
                        "Cancel Order Successfully",
                        HttpStatus.OK.value()
                )
        );
    }

    @PatchMapping("/{orderId}/confirm")
    public ResponseEntity<ApiResponse<OrderDTO>> confirmOrder(
            @PathVariable String orderId,
            @RequestParam String userId
    ){
        return ResponseEntity.ok(
                ApiResponse.success(
                        orderService.confirmOrder(orderId, userId),
                        "Confirm Order Successfully",
                        HttpStatus.OK.value()
                )
        );
    }

    @PatchMapping("/{orderId}/complete")
    public ResponseEntity<ApiResponse<OrderDTO>> completeOrder(
            @PathVariable String orderId,
            @RequestParam String userId
    ){
        return ResponseEntity.ok(
                ApiResponse.success(
                        orderService.completeOrder(orderId, userId),
                        "Complete Order Successfully",
                        HttpStatus.OK.value()
                )
        );
    }
}
