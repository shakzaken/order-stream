package com.yakir.orderstream.orders.common.events;

import java.time.Instant;

public class OrderDeliveredEvent {

    private String orderId;
    private String userId;
    private Instant deliveredAt;
    private Integer amount;

    public OrderDeliveredEvent() {
    }

    public OrderDeliveredEvent(String orderId, String userId, Integer amount){
        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
        this.deliveredAt = Instant.now();
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Instant getShippedAt() {
        return deliveredAt;
    }

    public void setShippedAt(Instant shippedAt) {
        this.deliveredAt = shippedAt;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    @Override
    public String toString() {
        return "OrderDeliveredEvent{" +
                "orderId='" + orderId + '\'' +
                ", userId='" + userId + '\'' +
                ", deliveredAt=" + deliveredAt +
                ", amount=" + amount +
                '}';
    }
}
