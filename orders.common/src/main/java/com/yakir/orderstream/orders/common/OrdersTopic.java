package com.yakir.orderstream.orders.common;

public enum OrdersTopic {
    ORDER_CREATED("orders.created"),
    ORDER_SHIPPED("orders.shipped"),
    ORDER_DELIVERED("orders.delivered");

    OrdersTopic(String s) {
    }
}