package com.example.MongoProj.Controller;

import com.example.MongoProj.Cache.AppCache;
import com.example.MongoProj.Entity.User;
import com.example.MongoProj.Service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@Tag(name="Admin APIs",description = "Get All Users, Create Admin & Update Config Doc")
public class AdminController {

    @Autowired
    AppCache appCache;

    @Autowired
    UserService userService;

    @GetMapping("/all-users")
    public ResponseEntity<?> getAllUsers() {
        List<User> users = userService.findAll();
        if (users != null && !users.isEmpty()) {
            return new ResponseEntity<>(users, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

        @PostMapping("/create-admin")
        public void createAdmin(@RequestBody User admin) {
            userService.saveAdmin(admin);
        }

        @GetMapping("/updateConfigDOC")
        public void update(){
        appCache.init();
        }



    }

