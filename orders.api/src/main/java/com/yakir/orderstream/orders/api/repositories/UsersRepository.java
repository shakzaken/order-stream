package com.yakir.orderstream.orders.api.repositories;

import com.yakir.orderstream.orders.api.models.users.User;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UsersRepository extends MongoRepository<User,String> {

    Optional<User> findByEmail(String email);
}
