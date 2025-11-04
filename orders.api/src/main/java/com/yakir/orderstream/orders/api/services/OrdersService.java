package com.yakir.orderstream.orders.api.services;

import com.yakir.orderstream.orders.api.models.orders.MessageResponse;
import com.yakir.orderstream.orders.api.models.orders.Order;
import com.yakir.orderstream.orders.api.models.orders.OrderCreate;
import com.yakir.orderstream.orders.api.models.orders.OrderStatus;

import java.util.List;

public interface OrdersService {

    public Order createOrder(String userId,OrderCreate orderCreate);
    public Order getOrderById(String orderId);
    public MessageResponse updateOrderStatus(String orderId,OrderStatus status);
    public List<Order> getUserOrders(String userId);

}
