package com.yakir.orderstream.orders.api.controllers;


import com.yakir.orderstream.orders.api.models.Order;
import com.yakir.orderstream.orders.api.services.OrdersService;
import com.yakir.orderstream.orders.api.services.UsersService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
public class OrdersController {


    private final OrdersService ordersService;
    private final UsersService usersService;

    public OrdersController(OrdersService ordersService, UsersService usersService){
        this.ordersService = ordersService;
        this.usersService = usersService;
    }

    @PostMapping
    public Order createOrder(@RequestBody Order orderDto){
        String userId = usersService.getUserIdFromContext();
        orderDto.setUserId(userId);
        return this.ordersService.createOrder(orderDto);
    }


}
