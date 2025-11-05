package com.yakir.orderstream.orders.api.services;


import com.yakir.orderstream.orders.api.events.OrderCreatedEvent;
import com.yakir.orderstream.orders.api.models.orders.Order;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;



@Service
public class OrdersPublisher {

    private final Logger logger = LoggerFactory.getLogger(OrdersPublisher.class);
    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;
    private final String ORDER_CREATED_TOPIC = "orders.created";

    public OrdersPublisher(KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate){
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishOrderCreated(Order order){
        try{
            OrderCreatedEvent event = mapOrderToEvent(order);
            logger.info("Publishing order created event: {}",event);
            kafkaTemplate.send(ORDER_CREATED_TOPIC,event.getOrderId(),event);
        }catch (Exception e){
            logger.error("Failed to publish order created event for order id: {}. Error: {}",order.getId(),e.getMessage());
        }

    }


    public OrderCreatedEvent mapOrderToEvent(Order order){
        return new OrderCreatedEvent(
                order.getId(),
                order.getUserId(),
                order.getTotal(),
                order.getCreatedAt()
        );
    }


}
