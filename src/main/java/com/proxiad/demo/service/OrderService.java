package com.proxiad.demo.service;

import com.proxiad.demo.dto.OrderRequest;
import com.proxiad.demo.dto.OrderResponse;

import java.util.Optional;

public interface OrderService {

    OrderResponse createOrder(OrderRequest request);

    Optional<OrderResponse> getOrderById(Long id);
}
