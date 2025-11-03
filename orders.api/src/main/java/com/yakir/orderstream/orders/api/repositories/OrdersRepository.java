package com.yakir.orderstream.orders.api.repositories;

import com.yakir.orderstream.orders.api.models.Order;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface OrdersRepository extends MongoRepository<Order,String> {
}
