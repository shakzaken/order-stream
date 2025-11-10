package com.yakir.orderstream.orders.api.services;

import com.yakir.orderstream.orders.api.models.orders.MessageResponse;
import com.yakir.orderstream.orders.common.Order;
import com.yakir.orderstream.orders.api.models.orders.OrderCreate;
import com.yakir.orderstream.orders.common.OrderStatus;
import com.yakir.orderstream.orders.api.repositories.OrdersRepository;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;




@Service
public class OrdersServiceImpl implements OrdersService {


    private final OrdersRepository orderRepository;
    private static final Logger logger = LoggerFactory.getLogger(OrdersServiceImpl.class);
    private final OrdersPublisher ordersPublisher;

    public OrdersServiceImpl(OrdersRepository ordersRepository,OrdersPublisher ordersPublisher){
        this.orderRepository = ordersRepository;
        this.ordersPublisher = ordersPublisher;
    }







    @Override
    public Order createOrder(String userId, OrderCreate orderCreate) {
        try{
            var order = processOrder(orderCreate,userId);
            var savedOrder = this.orderRepository.save(order);
            ordersPublisher.publishOrderCreated(savedOrder);
            return savedOrder;
        }catch (Exception exception){
            logger.error("Error creating order for user id: {}: {}", userId, exception.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error creating order");
        }

    }

    @Override
    public Order getOrderById(String orderId) {
        try{
            Optional<Order> optionalOrder = orderRepository.findById(orderId);
            if (optionalOrder.isEmpty()) {
                // log the exception
                logger.error("Order not found with id: {}", orderId);
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
            }
            return optionalOrder.get();
        }catch (Exception exception){
            logger.error("Error retrieving order with id: {}: {}", orderId, exception.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error retrieving order");
        }


    }

    @Override
    public MessageResponse updateOrderStatus(String orderId, OrderStatus status) {
        try{
            Optional<Order> optionalOrder = orderRepository.findById(orderId);
            if (optionalOrder.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
            }
            Order orderToUpdate = optionalOrder.get();
            orderToUpdate.setStatus(status);
            orderToUpdate.setUpdatedAt(Instant.now());
            orderRepository.save(orderToUpdate);
            return new MessageResponse("Order status updated successfully");
        }catch (Exception exception){
            logger.error("Error updating order status for id: {}: {}", orderId, exception.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error updating order status");
        }

    }

    @Override
    public List<Order> getUserOrders(String userId) {
        try{
            List<Order> userOrders = orderRepository.findByUserId(userId);
            return userOrders;
        }catch (Exception exception){
            logger.error("Error retrieving orders for user id: {}: {}", userId, exception.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error retrieving user orders");
        }
    }


    private Order processOrder(OrderCreate orderCreate,String userId){

        Order order = new Order();
        order.setItems(orderCreate.getItems());
        order.setUserId(userId);
        order.setCreatedAt(Instant.now());
        order.setUpdatedAt(Instant.now());
        order.setStatus(OrderStatus.CREATED);

        int total  = 0;
        for (var item : order.getItems()){
            total += item.getPrice() * item.getQuantity();
        }
        order.setTotal(total);
        return order;
    }
}
