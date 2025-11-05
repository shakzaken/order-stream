package com.yakir.orderstream.orders.api.models.orders;

import com.fasterxml.jackson.annotation.JsonValue;

public enum OrderStatus {
    CREATED("CREATED"),
    PACKED("PACKED"),
    SHIPPED("SHIPPED")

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
