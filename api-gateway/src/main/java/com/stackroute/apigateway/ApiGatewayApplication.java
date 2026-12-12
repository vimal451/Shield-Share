package com.stackroute.apigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

    /** Service ids are the lower-case spring.application.name values registered in Eureka. */
    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("user-service", r -> r.path("/user-service/**").uri("lb://user-service"))
                .route("filetransfer-service", r -> r.path("/api/v1/**").uri("lb://filetransfer-service"))
                .route("admin-service", r -> r.path("/admin/**").uri("lb://admin-service"))
                .route("authentication-service", r -> r.path("/api/auth/**").uri("lb://authentication-service"))
                .build();
    }
}
