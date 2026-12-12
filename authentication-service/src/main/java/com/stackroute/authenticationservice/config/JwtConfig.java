package com.stackroute.authenticationservice.config;

import com.stackroute.common.security.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JwtConfig {
    @Bean
    public JwtUtil jwtUtil(@Value("${jwt.secret}") String secret,
                           @Value("${jwt.ttl-millis:86400000}") long ttl) {
        return new JwtUtil(secret, ttl);
    }
}
