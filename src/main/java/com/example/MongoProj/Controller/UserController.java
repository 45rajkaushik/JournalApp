package com.example.MongoProj.Controller;

import com.example.MongoProj.ApiResponse.WeatherResponse;
import com.example.MongoProj.Entity.Journal;
import com.example.MongoProj.Entity.User;
import com.example.MongoProj.Repository.UserRepo;
import com.example.MongoProj.Service.JournalService;
import com.example.MongoProj.Service.UserService;
import com.example.MongoProj.Service.WeatherService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@Slf4j
@RestController
@RequestMapping("/user")
@Tag(name="User APIs",description = "Weather, Update & Delete")
public class UserController {
    @Autowired
    UserService userService;
    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    UserRepo userRepo;
    @Autowired
    WeatherService weatherService;

    @GetMapping
    public ResponseEntity<?>greetings(){
        String name=SecurityContextHolder.getContext().getAuthentication().getName();
        WeatherResponse response=weatherService.getWeather("Mumbai");
        String greeting="";
        if(response!=null) {
           greeting= "Hi " + name +" weather feels like "+response.getCurrent().getFeelslike();
        }
        return new ResponseEntity<>(greeting,HttpStatus.OK);
    }

    @PutMapping
    public ResponseEntity<Void> update(@RequestBody User user) {
        log.info("Inside update method");
        Authentication auth=SecurityContextHolder.getContext().getAuthentication();
        String username=auth.getName();
        User user1 = userService.findByUsername(username);
        if (user1 != null) {
            user1.setUsername(user.getUsername());
            user1.setPassword(passwordEncoder.encode(user.getPassword()));
            userService.save(user1);
        }
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @DeleteMapping
    public ResponseEntity<Void> delete() {
        Authentication auth=SecurityContextHolder.getContext().getAuthentication();
        String username=auth.getName();
        userRepo.deleteByUsername(username);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}