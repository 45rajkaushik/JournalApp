package com.example.MongoProj.Configuration;

import com.example.MongoProj.Service.UserDetailsServiceImpl;
import com.example.MongoProj.filter.JwtFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
     @Autowired
     UserDetailsServiceImpl userDetailsService;

     @Autowired
     JwtFilter jwtFilter;

     @Bean
      public SecurityFilterChain filterChain(HttpSecurity http) throws Exception{

          http.authorizeHttpRequests(req->
                          req.requestMatchers("/home/").permitAll()
                          .requestMatchers("/journal/**","/user/**").authenticated()
                          .requestMatchers("/admin/**").hasRole("ADMIN")
                          .anyRequest().permitAll());
          http.csrf(AbstractHttpConfigurer::disable).
                           sessionManagement(session->session
                          .sessionCreationPolicy(SessionCreationPolicy.STATELESS));
          http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
          return http.build();
      }
      @Bean
      public DaoAuthenticationProvider daoAuthenticationProvider(){
          DaoAuthenticationProvider provider=new DaoAuthenticationProvider();
          provider.setUserDetailsService(userDetailsService);
          provider.setPasswordEncoder(passwordEncoder());
          return provider;
      }


      @Bean
      public PasswordEncoder passwordEncoder(){
          return new BCryptPasswordEncoder();
      }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration auth) throws Exception {
        return auth.getAuthenticationManager();
    }

}
