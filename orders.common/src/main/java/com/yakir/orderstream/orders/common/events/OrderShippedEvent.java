package com.yakir.orderstream.orders.common.events;

import java.time.Instant;

public class OrderShippedEvent {

    private String orderId;
    private String userId;
    private Instant shippedAt;
    private Integer amount;

    public OrderShippedEvent() {
    }

    public OrderShippedEvent(String orderId,String userId,Integer amount){
        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
        this.shippedAt = Instant.now();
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
        return shippedAt;
    }

    public void setShippedAt(Instant shippedAt) {
        this.shippedAt = shippedAt;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    @Override
    public String toString() {
        return "OrderShippedEvent{" +
                "orderId='" + orderId + '\'' +
                ", userId='" + userId + '\'' +
                ", shippedAt=" + shippedAt +
                ", amount=" + amount +
                '}';
    }
}
