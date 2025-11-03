package com.yakir.orderstream.orders.api.controllers;

import com.yakir.orderstream.orders.api.models.User;
import com.yakir.orderstream.orders.api.models.UserLogin;
import com.yakir.orderstream.orders.api.services.UsersService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/users")
@RestController
public class UsersController {


    private final UsersService usersService;

    public UsersController(UsersService usersService){
        this.usersService = usersService;
    }

    @GetMapping
    public List<User> getUsers(){

        return this.usersService.getAllUsers();
    }

    @PostMapping("/register")
    public User createUser(@RequestBody User user){
        return this.usersService.createUser(user);
    }

    @PostMapping("/login")
    public String login(@RequestBody UserLogin userLogin){
        return this.usersService.login(userLogin);
    }

    @GetMapping("/current-user")
    public String currentUser(){
        var userId = this.usersService.getUserIdFromContext();
        return userId;
    }






}
