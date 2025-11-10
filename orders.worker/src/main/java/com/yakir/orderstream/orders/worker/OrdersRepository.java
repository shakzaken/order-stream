package com.yakir.orderstream.orders.worker;

import com.yakir.orderstream.orders.common.Order;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface OrdersRepository extends MongoRepository<Order, String> {
    // update order status

}
