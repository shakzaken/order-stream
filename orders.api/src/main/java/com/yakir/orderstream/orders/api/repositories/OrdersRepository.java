package com.yakir.orderstream.orders.api.repositories;

import com.yakir.orderstream.orders.api.models.orders.Order;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;


public interface OrdersRepository extends MongoRepository<Order,String> {
    List<Order> findByUserId(String userId);
}
