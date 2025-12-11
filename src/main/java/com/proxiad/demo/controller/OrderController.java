package com.proxiad.demo.controller;

import com.proxiad.demo.dto.OrderRequest;
import com.proxiad.demo.dto.OrderResponse;
import com.proxiad.demo.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) throws InterruptedException {
//        long delay = ThreadLocalRandom.current().nextLong(500, 5000);
//        Thread.sleep(delay);
        return ResponseEntity.ok(orderService.createOrder(request));
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) throws InterruptedException {
//        long delay = ThreadLocalRandom.current().nextLong(500, 5000);
//        Thread.sleep(delay);
        return ResponseEntity.of(orderService.getOrderById(id));
    }
}
