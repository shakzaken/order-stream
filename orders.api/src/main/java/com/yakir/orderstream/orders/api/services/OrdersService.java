package com.yakir.orderstream.orders.api.services;

import com.yakir.orderstream.orders.api.models.MessageResponse;
import com.yakir.orderstream.orders.api.models.Order;
import com.yakir.orderstream.orders.api.models.OrderCreate;
import com.yakir.orderstream.orders.api.models.OrderStatus;

import java.util.List;

public interface OrdersService {

    public Order createOrder(String userId,OrderCreate orderCreate);
    public Order getOrderById(String orderId);
    public MessageResponse updateOrderStatus(String orderId,OrderStatus status);
    public List<Order> getUserOrders(String userId);

}
