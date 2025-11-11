package com.yakir.orderstream.orders.worker;


import com.yakir.orderstream.orders.common.Order;
import com.yakir.orderstream.orders.common.OrderStatus;
import com.yakir.orderstream.orders.common.Topics;
import com.yakir.orderstream.orders.common.events.OrderDeliveredEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class SchedulerService {

    private static final Logger logger = LoggerFactory.getLogger(SchedulerService.class);

    // 1 minutes
    public static final long WAIT_TIME = 60000L ;
    private final OrdersRepository ordersRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public SchedulerService(OrdersRepository ordersRepository, KafkaTemplate<String,Object> kafkaTemplate){
        this.ordersRepository = ordersRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedRate = WAIT_TIME)
    public void checkForDeliveredOrders(){
        List<Order> orderList = ordersRepository.findByStatus(OrderStatus.SHIPPED);
        List<Order> filteredOrders = orderList.stream().filter(order -> {
            Duration duration = Duration.between(order.getUpdatedAt(),Instant.now());
            return duration.toMinutes() > 5;
        }).toList();

        for (Order order : filteredOrders) {
            logger.info("Updating order status to DELIVERED for order id: {}", order.getId());
            updateOrderStatus(order);
        }
    }


    public void updateOrderStatus(Order order){
        try{
            var optionalOrder = ordersRepository.findById(order.getId());
            if (optionalOrder.isEmpty()){
                throw new IllegalArgumentException("Order not found with id: " + order.getId());
            }
            var orderFromDb = optionalOrder.get();
            orderFromDb.setUpdatedAt(Instant.now());
            orderFromDb.setStatus(OrderStatus.DELIVERED);
            ordersRepository.save(orderFromDb);
            logger.info("Order status updated to DELIVERED for order id: {}", order.getId());
            sendOrderDeliveredEvent(orderFromDb);
        }catch (Exception exception){
            logger.error("error updating order status for order id: {}", order.getId(), exception);
        }

    }

    public void sendOrderDeliveredEvent(Order order){
        try{
            kafkaTemplate.send(Topics.ORDERS_DELIVERED,
                    new OrderDeliveredEvent(order.getId(),order.getUserId(),order.getTotal()));
            logger.info("OrderDeliveredEvent sent for order id: {}", order.getId());
        }catch (Exception exception){
            logger.error("error sending OrderDeliveredEvent for order id: {}", order.getId(), exception);
        }
    }
}
