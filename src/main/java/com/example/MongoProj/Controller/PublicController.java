package com.example.MongoProj.Controller;

import com.example.MongoProj.DTO.UserDto;
import com.example.MongoProj.Entity.User;
import com.example.MongoProj.Service.UserDetailsServiceImpl;
import com.example.MongoProj.Service.UserService;
import com.example.MongoProj.Utils.JwtUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/public")
@Tag(name="Public APIs")

public class PublicController {
    @Autowired
    private UserService userService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/healthCheck")
    public String healthcheck(){
        return "Health-OK";
    }


    @PostMapping("/signup")
    public ResponseEntity<?> saveEntry(UserDto user) {
        try {
            User newUser=new User();
            newUser.setUsername(user.getUsername());
            newUser.setPassword(user.getPassword());
            newUser.setEmail(user.getEmail());
            newUser.setSentimentAnalysis(user.getSentimentAnalysis());
            return new ResponseEntity<>(userService.saveNewUser(newUser), HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("login")
    public ResponseEntity<?>login(@RequestBody User user) {
        try {
            Authentication authentication=authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(user.getUsername(),user.getPassword()));
            UserDetails userDetails=userDetailsService.loadUserByUsername(user.getUsername());
            String jwt=jwtUtil.generateToken(userDetails.getUsername());
            return new ResponseEntity<>(jwt,HttpStatus.OK);
        } catch (Exception e) {
            log.error("Exception Occurred while Create Authentication Token",e);
            return new ResponseEntity<>("Incorrect userName or password",HttpStatus.BAD_REQUEST);
        }
    }
}
