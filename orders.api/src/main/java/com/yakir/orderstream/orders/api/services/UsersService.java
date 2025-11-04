package com.yakir.orderstream.orders.api.services;

import com.yakir.orderstream.orders.api.models.users.User;
import com.yakir.orderstream.orders.api.models.users.UserCreate;
import com.yakir.orderstream.orders.api.models.users.UserLogin;
import com.yakir.orderstream.orders.api.repositories.UsersRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;


@Service
public class UsersService {



    private final UsersRepository usersRepository;
    private final AuthService authService;

    private final Logger logger = LoggerFactory.getLogger(UsersService.class);

    public UsersService(UsersRepository usersRepository, AuthService authService){
        this.usersRepository = usersRepository;
        this.authService = authService;
    }

    public User createUser(UserCreate userCreate){
        var existingUser = this.usersRepository.findByEmail(userCreate.getEmail());
        if (existingUser.isPresent()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already in use");
        }
        try{
            User user = new User();
            user.setEmail(userCreate.getEmail());
            user.setUsername(userCreate.getUsername());
            user.setPassword(userCreate.getPassword());
            user.setCreatedAt(Instant.now());

            var hashPassword = authService.hashPassword(user.getPassword());
            user.setPassword(hashPassword);
            User createdUser = this.usersRepository.save(user);
            return createdUser;
        }catch (Exception exception){
            logger.error("Error creating user with email {}: {}", userCreate.getEmail(), exception.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error creating user");
        }

    }

    public List<User> getAllUsers(){
        try{
            var users = this.usersRepository.findAll();
            return users;
        }catch (Exception exception){
            logger.error("Error retrieving users: {}", exception.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error retrieving users");
        }

    }

    public String login(UserLogin userLogin){

        var optionalUser = usersRepository.findByEmail(userLogin.getEmail());
        if (optionalUser.isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid email or password");
        }
        var userFromDb = optionalUser.get();

        boolean results = authService.comparePassword(userLogin.getPassword(),userFromDb.getPassword());
        if (!results){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid email or password");
        }

        try{
            String jwt = authService.createJwt(userFromDb.getId());
            return jwt;
        }catch (Exception e){
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to create JWT token");
        }
    }


    public String getUserIdFromContext(){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User is not authenticated");
        }

        Object principal = auth.getPrincipal();
        if (principal instanceof String) {
            return (String)principal;
        }

        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to retrieve user ID from context");

    }
}
