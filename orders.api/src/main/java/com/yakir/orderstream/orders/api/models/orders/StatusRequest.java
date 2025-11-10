package com.yakir.orderstream.orders.api.models.orders;

import com.yakir.orderstream.orders.common.OrderStatus;
import jakarta.validation.constraints.NotNull;

public class StatusRequest {

    @NotNull
    private OrderStatus orderStatus;

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }
}
