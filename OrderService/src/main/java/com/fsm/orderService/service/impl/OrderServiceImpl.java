package com.fsm.orderService.service.impl;

import com.fsm.orderService.dto.order.OrderDTO;
import com.fsm.orderService.dto.order.OrderItemDTO;
import com.fsm.orderService.entity.*;
import com.fsm.orderService.repository.CartRepository;
import com.fsm.orderService.repository.FigureRepository;
import com.fsm.orderService.repository.OrderRepository;
import com.fsm.orderService.repository.StockHistoryRepository;
import com.fsm.orderService.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final FigureRepository figureRepository;
    private final StockHistoryRepository stockHistoryRepository;

    @Override
    public OrderDTO checkout(String userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("User doesn't have Cart yet"));

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart items is empty");
        }

        // Pha 1: Validate toàn bộ item trước khi ghi DB
        List<Figure> figuresToUpdate = new ArrayList<>();
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem item : cart.getItems()) {
            Figure figure = figureRepository.findById(item.getFigureId())
                    .orElseThrow(() -> new RuntimeException("Figure " + item.getFigureId() + " doesn't exist"));

            if (!figure.isActive()) {
                throw new RuntimeException("Figure " + item.getFigureId() + " is not active");
            }
            if (figure.getQuantity() < item.getQuantity()) {
                throw new RuntimeException("Required quantity is greater than figure quantity");
            }

            BigDecimal unitPrice = figure.getPrice(); // nhớ đồng bộ BigDecimal
            totalAmount = totalAmount.add(unitPrice.multiply(BigDecimal.valueOf(item.getQuantity())));

            orderItems.add(OrderItem.builder()
                    .figureId(figure.getId())
                    .figureName(figure.getName())
                    .quantity(item.getQuantity())
                    .unitPrice(unitPrice)
                    .build());

            figuresToUpdate.add(figure);
        }

        // Pha 2: Lưu Order để có id, sau đó trừ kho + ghi lịch sử + clear cart
        Order order = Order.builder()
                .userId(userId)
                .status(OrderStatus.PENDING)
                .items(orderItems)
                .totalAmount(totalAmount)
                .createdAt(LocalDateTime.now())
                .build();
        Order savedOrder = orderRepository.save(order);

        for (int i = 0; i < cart.getItems().size(); i++) {
            CartItem item = cart.getItems().get(i);
            Figure figure = figuresToUpdate.get(i);

            int beforeQuantity = figure.getQuantity();
            int afterQuantity = beforeQuantity - item.getQuantity();

            figure.setQuantity(afterQuantity);
            figureRepository.save(figure);

            stockHistoryRepository.save(StockHistory.builder()
                    .figureId(figure.getId())
                    .type(StockType.EXPORT)
                    .quantity(item.getQuantity())
                    .beforeQuantity(beforeQuantity)
                    .afterQuantity(afterQuantity)
                    .referenceId(savedOrder.getId())
                    .note("Checkout Order " + savedOrder.getId())
                    .createdAt(LocalDateTime.now())
                    .build());
        }

        cart.setItems(new ArrayList<>());
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);

        return mapOrderToDto(savedOrder);
    }

    @Override
    public List<OrderDTO> getOrders(String userId) {
        List<Order> orders = orderRepository.findByUserId(userId);
        if (orders == null || orders.isEmpty()) {
            throw new RuntimeException("User hasn't ordered anything yet");
        }
        return orders.stream().map(this::mapOrderToDto).toList();
    }

    @Override
    public OrderDTO getOrderDetail(String orderId, String userId) {

        Order order = orderRepository.findById(orderId).orElseThrow(
                () -> new RuntimeException("Order doesn't exist")
        );
        if(!order.getUserId().equals(userId)){
            throw new RuntimeException("User doesn't have this order");
        }
        return mapOrderToDto(order);
    }

    @Override
    public OrderDTO cancelOrder(String orderId, String userId) {
        Order order = orderRepository.findById(orderId).orElseThrow(
                () -> new RuntimeException("Order doesn't exist")
        );
        if(!order.getUserId().equals(userId)){
            throw new RuntimeException("User doesn't have this order");
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Order status is not PENDING to cancel");
        }
        List<OrderItem> orderItems = order.getItems();
        if (orderItems == null || orderItems.isEmpty()) {
            throw new RuntimeException("User hasn't ordered anything yet");
        }

        //Hoàn trả tồn
        for (OrderItem item : orderItems) {
            Figure figure = figureRepository.findById(item.getFigureId()).orElseThrow(
                    () -> new RuntimeException("Figure " + item.getFigureId() + " doesn't exist")
            );
            Integer newQuantity = figure.getQuantity() + item.getQuantity();

            StockHistory stockHistory = StockHistory
                    .builder()
                    .figureId(item.getFigureId())
                    .type(StockType.IMPORT)
                    .quantity(item.getQuantity())
                    .beforeQuantity(figure.getQuantity())
                    .afterQuantity(newQuantity)
                    .referenceId(order.getId())
                    .note("Cancel Order " + order.getId())
                    .build();
            stockHistoryRepository.save(stockHistory);

            figure.setQuantity(newQuantity);
            figureRepository.save(figure);
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        return mapOrderToDto(order);
    }

    @Override
    public OrderDTO confirmOrder(String orderId, String userId) {
        Order order = orderRepository.findById(orderId).orElseThrow(
                () -> new RuntimeException("Order doesn't exist")
        );
        if(!order.getUserId().equals(userId)){
            throw new RuntimeException("User doesn't have this order");
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Order status is not PENDING to confirm");
        }
        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);
        return mapOrderToDto(order);
    }

    @Override
    public OrderDTO completeOrder(String orderId, String userId) {
        Order order = orderRepository.findById(orderId).orElseThrow(
                () -> new RuntimeException("Order doesn't exist")
        );
        if(!order.getUserId().equals(userId)){
            throw new RuntimeException("User doesn't have this order");
        }
        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new RuntimeException("Order status is not confirmed before");
        }
        order.setStatus(OrderStatus.COMPLETED);
        orderRepository.save(order);
        return mapOrderToDto(order);
    }

    private OrderDTO mapOrderToDto(Order save) {
        List<OrderItemDTO> dtoList =
                save.getItems() == null ? new ArrayList<>() :
                save.getItems().stream()
                        .map((item) ->
                                OrderItemDTO
                                        .builder()
                                        .figureId(item.getFigureId())
                                        .figureName(item.getFigureName())
                                        .quantity(item.getQuantity())
                                        .unitPrice(item.getUnitPrice())
                                        .build()
                        ).toList();
        return OrderDTO
                .builder()
                .id(save.getId())
                .userId(save.getUserId())
                .items(dtoList)
                .totalAmount(save.getTotalAmount())
                .status(save.getStatus())
                .createdAt(save.getCreatedAt())
                .build();
    }

}
