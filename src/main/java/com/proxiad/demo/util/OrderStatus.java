package com.proxiad.demo.util;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OrderStatus {

    CREATED("created"),
    PENDING("pending"),
    COMPLETED("completed");

    private final String status;
}
