package com.yakir.orderstream.orders.api.services;

import com.yakir.orderstream.orders.api.models.User;
import com.yakir.orderstream.orders.api.repositories.UsersRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;


@Service
public class UsersService {



    private UsersRepository usersRepository;

    public UsersService(UsersRepository usersRepository){
        this.usersRepository = usersRepository;
    }

    public User createUser(User userDto){
        userDto.setCreatedAt(Instant.now());
        User createdUser = this.usersRepository.save(userDto);
        return createdUser;
    }

    public List<User> getAllUsers(){
        var users = this.usersRepository.findAll();
        return users;
    }
}
