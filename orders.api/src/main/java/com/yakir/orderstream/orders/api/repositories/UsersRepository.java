package com.yakir.orderstream.orders.api.repositories;

import com.yakir.orderstream.orders.api.models.User;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UsersRepository extends MongoRepository<User,String> {
}
