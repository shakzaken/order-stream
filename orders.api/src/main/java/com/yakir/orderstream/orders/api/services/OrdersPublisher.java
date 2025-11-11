package com.yakir.orderstream.orders.api.services;



import com.yakir.orderstream.orders.common.Order;
import com.yakir.orderstream.orders.common.Topics;
import com.yakir.orderstream.orders.common.events.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;



@Service
public class OrdersPublisher {

    private final Logger logger = LoggerFactory.getLogger(OrdersPublisher.class);
    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;


    public OrdersPublisher(KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate){
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishOrderCreated(Order order){
        try{
            OrderCreatedEvent event = mapOrderToEvent(order);
            logger.info("Publishing order created event: {}",event);
            kafkaTemplate.send(Topics.ORDERS_CREATED,event.getOrderId(),event);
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
