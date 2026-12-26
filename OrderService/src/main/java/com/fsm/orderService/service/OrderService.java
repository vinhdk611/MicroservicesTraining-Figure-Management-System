package com.fsm.orderService.service;

import com.fsm.orderService.dto.order.OrderDTO;

import java.util.List;

public interface OrderService {
    OrderDTO checkout(String userId);

    List<OrderDTO> getOrders(String userId);

    OrderDTO getOrderDetail(String orderId, String userId);

    OrderDTO cancelOrder(String orderId, String userId);

    OrderDTO confirmOrder(String orderId, String userId);

    OrderDTO completeOrder(String orderId, String userId);
}
