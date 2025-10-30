package com.yakir.orderstream.orders.api.controllers;

import com.yakir.orderstream.orders.api.models.User;
import com.yakir.orderstream.orders.api.repositories.UsersRepository;
import com.yakir.orderstream.orders.api.services.UsersService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/users")
@RestController
public class UsersController {


    private UsersService usersService;

    public UsersController(UsersService usersService){
        this.usersService = usersService;
    }

    @GetMapping
    public List<User> getUsers(){

        return this.usersService.getAllUsers();
    }

    @PostMapping
    public User createUser(@RequestBody User user){
        return this.usersService.createUser(user);
    }

    @PostMapping
    public String login(@RequestBody UserLogin userLogin){

    }

    @GetMapping("/current-user")
    public String currentUser(){

    }


}
