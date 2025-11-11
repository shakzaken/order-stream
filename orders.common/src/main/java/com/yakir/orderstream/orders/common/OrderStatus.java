package com.yakir.orderstream.orders.common;

import com.fasterxml.jackson.annotation.JsonValue;

public enum OrderStatus {
    CREATED("CREATED"),
    SHIPPED("SHIPPED"),
    DELIVERED("DELIVERED")

    ;
    private final String value;
    OrderStatus(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    public static OrderStatus fromValue(String value) {
        for (OrderStatus status : OrderStatus.values()) {
            if (status.value.equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown order status: " + value);
    }
}
