package com.yakir.orderstream.orders.worker;

import com.yakir.orderstream.orders.common.Order;

import com.yakir.orderstream.orders.common.OrderStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface OrdersRepository extends MongoRepository<Order, String> {
    // update order status
    List<Order> findByStatus(OrderStatus status);
}
