package com.yakir.orderstream.orders.audit;

public enum Action {

    ORDER_CREATED ("ORDER_CREATED"),
    ORDER_SHIPPED ("ORDER_SHIPPED"),
    ORDER_DELIVERED ("ORDER_DELIVERED");

    private final String action;

    Action(String action){
        this.action = action;
    }
}
