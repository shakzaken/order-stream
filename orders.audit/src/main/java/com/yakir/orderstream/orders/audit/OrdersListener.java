package com.yakir.orderstream.orders.audit;

import com.yakir.orderstream.orders.common.Topics;
import com.yakir.orderstream.orders.common.events.OrderCreatedEvent;
import com.yakir.orderstream.orders.common.events.OrderDeliveredEvent;
import com.yakir.orderstream.orders.common.events.OrderShippedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;


@Component
public class OrdersListener {

    private final Logger logger = LoggerFactory.getLogger(OrdersListener.class);
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final AuditRecordsRepository auditRepository;


    public OrdersListener(KafkaTemplate<String,Object> kafkaTemplate,AuditRecordsRepository auditRepository){
        this.kafkaTemplate = kafkaTemplate;
        this.auditRepository = auditRepository;
    }

    @KafkaListener(topics = Topics.ORDERS_CREATED,groupId = "audit-group")
    public void handleOrderCreated(OrderCreatedEvent orderCreatedEvent){
        try{
            logger.info("received order created event: {}", orderCreatedEvent);
            AuditRecord auditRecord = new AuditRecord(Action.ORDER_CREATED,
                    orderCreatedEvent.getOrderId(),orderCreatedEvent.getUserId());
            auditRepository.save(auditRecord);
        }catch (Exception exception){
            logger.error("error processing order created event: {}", orderCreatedEvent, exception);
        }

    }

    @KafkaListener(topics = Topics.ORDERS_SHIPPED, groupId = "audit-group")
    public void handleOrderShipped(OrderShippedEvent orderShippedEvent){
        try{
            logger.info("received order shipped event: {}", orderShippedEvent);
            AuditRecord auditRecord = new AuditRecord(Action.ORDER_SHIPPED,
                    orderShippedEvent.getOrderId(),orderShippedEvent.getUserId());
            auditRepository.save(auditRecord);
        }catch (Exception exception){
            logger.error("error processing order shipped event: {}", orderShippedEvent, exception);
        }
    }

    @KafkaListener(topics = Topics.ORDERS_DELIVERED, groupId = "audit-group")
    public void handleOrderDelivered(OrderDeliveredEvent orderDeliveredEvent){
        try{
            logger.info("received order delivered event: {}", orderDeliveredEvent);
            AuditRecord auditRecord = new AuditRecord(Action.ORDER_DELIVERED,
                    orderDeliveredEvent.getOrderId(),orderDeliveredEvent.getUserId());
            auditRepository.save(auditRecord);
        }catch (Exception exception){
            logger.error("error processing order delivered event: {}", orderDeliveredEvent, exception);
        }
    }




}
