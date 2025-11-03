package com.yakir.orderstream.orders.api.services;

import com.yakir.orderstream.orders.api.models.User;
import com.yakir.orderstream.orders.api.models.UserLogin;
import com.yakir.orderstream.orders.api.repositories.UsersRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;


@Service
public class UsersService {



    private final UsersRepository usersRepository;
    private final AuthService authService;

    public UsersService(UsersRepository usersRepository, AuthService authService){
        this.usersRepository = usersRepository;
        this.authService = authService;
    }

    public User createUser(User userDto){
        userDto.setCreatedAt(Instant.now());
        var hashPassword = authService.hashPassword(userDto.getPassword());
        userDto.setPassword(hashPassword);
        User createdUser = this.usersRepository.save(userDto);
        return createdUser;
    }

    public List<User> getAllUsers(){
        var users = this.usersRepository.findAll();
        return users;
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
