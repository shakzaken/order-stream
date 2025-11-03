package com.yakir.orderstream.orders.api.services;

import com.yakir.orderstream.orders.api.models.Order;
import com.yakir.orderstream.orders.api.models.OrderStatus;
import com.yakir.orderstream.orders.api.repositories.OrdersRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class OrdersService {


    private final OrdersRepository orderRepository;

    public OrdersService(OrdersRepository ordersRepository){
        this.orderRepository = ordersRepository;
    }

    public Order createOrder(Order orderDto){

        processOrder(orderDto);
        var savedOrder = this.orderRepository.save(orderDto);
        return savedOrder;
    }

    private void processOrder(Order order){
        order.setCreatedAt(Instant.now());
        order.setUpdatedAt(Instant.now());
        order.setStatus(OrderStatus.CREATED);

        int total  = 0;
        for (var item : order.getItems()){
            total += item.getPrice() * item.getQuantity();
        }
        order.setTotal(total);
    }
}
