package com.yakir.orderstream.orders.api.controllers;


import com.yakir.orderstream.orders.api.models.orders.MessageResponse;
import com.yakir.orderstream.orders.api.models.orders.Order;
import com.yakir.orderstream.orders.api.models.orders.OrderCreate;
import com.yakir.orderstream.orders.api.models.orders.OrderStatus;
import com.yakir.orderstream.orders.api.services.OrdersServiceImpl;
import com.yakir.orderstream.orders.api.services.UsersService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrdersController {


    private final OrdersServiceImpl ordersService;
    private final UsersService usersService;

    public OrdersController(OrdersServiceImpl ordersService, UsersService usersService){
        this.ordersService = ordersService;
        this.usersService = usersService;
    }

    @PostMapping
    public Order createOrder(@Valid @RequestBody OrderCreate orderDto){
        String userId = usersService.getUserIdFromContext();
        return this.ordersService.createOrder(userId,orderDto);
    }

    @GetMapping("/{orderId}")
    public Order getOrderById(@PathVariable String orderId){
        return this.ordersService.getOrderById(orderId);
    }

    @GetMapping("/user")
    public List<Order> getUserOrders(){
        String userId = usersService.getUserIdFromContext();
        return this.ordersService.getUserOrders(userId);
    }

    @PatchMapping("/{orderId}/status")
    public MessageResponse updateOrderStatus(@PathVariable String orderId, @RequestBody OrderStatus status){
        return this.ordersService.updateOrderStatus(orderId,status);
    }



}
