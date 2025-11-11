package com.yakir.orderstream.orders.worker.listener;


import com.yakir.orderstream.orders.common.Order;
import com.yakir.orderstream.orders.common.OrderStatus;
import com.yakir.orderstream.orders.common.Topics;
import com.yakir.orderstream.orders.common.events.OrderCreatedEvent;
import com.yakir.orderstream.orders.common.events.OrderShippedEvent;
import com.yakir.orderstream.orders.worker.OrdersRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Random;

@Component
public class OrdersListener {

    private static final Logger logger = LoggerFactory.getLogger(OrdersListener.class);
    private final Random random = new Random();
    private final OrdersRepository ordersRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public OrdersListener(OrdersRepository ordersRepository, KafkaTemplate<String,Object> kafkaTemplate){
        this.ordersRepository = ordersRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = Topics.ORDERS_CREATED,groupId = "orders-worker-group")
    public void handleOrderCreated(OrderCreatedEvent orderCreatedEvent){
        logger.info("Received message from orders.created topic: {}", orderCreatedEvent);

        try {
            simulateWork();
            updateOrderStatus(orderCreatedEvent.getOrderId(),OrderStatus.SHIPPED);
            logger.info("Successfully processed order message id: {}", orderCreatedEvent.getOrderId());
        } catch (InterruptedException e) {
            logger.error("Error processing order message id: {}", orderCreatedEvent.getOrderId(), e);
            Thread.currentThread().interrupt();
        }
    }

    private void simulateWork() throws InterruptedException {
        int waitTimeSeconds = random.nextInt(5) + 1; // Random time between 1-5 seconds
        logger.debug("Simulating work for {} seconds", waitTimeSeconds);
        Thread.sleep(waitTimeSeconds * 1000L);
        logger.debug("Work simulation completed");
    }

    private void updateOrderStatus(String orderId, OrderStatus status){
        try{
            var optionalOrder = ordersRepository.findById(orderId);
            if (optionalOrder.isEmpty()){
                throw new IllegalArgumentException("Order not found with id: " + orderId);
            }
            var order = optionalOrder.get();
            order.setStatus(status);
            order.setUpdatedAt(Instant.now());
            var savedOrder = ordersRepository.save(order);
            publishOrderShipped(savedOrder);
        }catch (Exception exception){
            logger.error("Failed to update order status for order id: {}. Error: {}",orderId,exception.getMessage());
        }

    }

    private void publishOrderShipped(Order order){
        try{
            OrderShippedEvent orderShippedEvent = new OrderShippedEvent(order.getId(),order.getUserId(),order.getTotal());
            kafkaTemplate.send(Topics.ORDERS_SHIPPED,order.getId(),orderShippedEvent);
            logger.info("Publishing order shipped event for order {}", order.getId());
        }catch (Exception exception){
            logger.error("Failed to publish order shipped event for order id: {}. Error: {}",order.getId(),exception.getMessage());
        }

    }
}
