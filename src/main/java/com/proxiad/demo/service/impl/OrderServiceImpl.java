package com.proxiad.demo.service.impl;

import com.proxiad.demo.dto.OrderRequest;
import com.proxiad.demo.dto.OrderResponse;
import com.proxiad.demo.model.Order;
import com.proxiad.demo.model.OrderItem;
import com.proxiad.demo.repository.OrderRepository;
import com.proxiad.demo.service.OrderService;
import com.proxiad.demo.util.OrderStatus;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        Order order = Order.builder()
                .customerId(request.getCustomerId())
                .status(OrderStatus.CREATED)
                .build();

        List<OrderItem> items = request.getItems().stream()
                .map(item -> OrderItem.builder()
                        .productId(item.getProductId())
                        .quantity(item.getQuantity())
                        .build())
                .toList();

        order.setItems(items);
        Order savedOrder = orderRepository.save(order);

        return mapToResponse(savedOrder);
    }

    public Optional<OrderResponse> getOrderById(Long id) {
        return orderRepository.findById(id).map(this::mapToResponse);
    }

    private OrderResponse mapToResponse(Order order) {
        return OrderResponse.builder()
                .orderId(order.getId())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .items(order.getItems().stream()
                        .map(item -> OrderResponse.OrderItemResponse.builder()
                                .productId(item.getProductId())
                                .quantity(item.getQuantity())
                                .price(BigDecimal.valueOf(9.99)) // Simplified pricing
                                .build())
                        .toList())
                .total(calculateTotal(order.getItems()))
                .build();
    }

    private BigDecimal calculateTotal(List<OrderItem> items) {
        return items.stream()
                .map(item -> BigDecimal.valueOf(item.getQuantity() * 9.99))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}