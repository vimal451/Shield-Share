package com.stackroute.apigateway;

import com.stackroute.common.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "eureka.client.enabled=false",
        "spring.cloud.discovery.enabled=false",
        "jwt.secret=test-secret-test-secret-test-secret-12"})
@AutoConfigureWebTestClient
class ApiGatewayApplicationTests {

    @LocalServerPort int port;
    @Autowired WebTestClient web;
    @Autowired RouteLocator routes;

    @Test
    void allFourServicesAreRouted() {
        List<String> ids = routes.getRoutes().map(r -> r.getId()).collectList().block();
        assertTrue(ids.containsAll(List.of("user-service", "filetransfer-service", "admin-service", "authentication-service")), ids.toString());
    }

    @Test
    void protectedPathWithoutTokenIs401() {
        web.get().uri("/api/v1/route/").exchange().expectStatus().isUnauthorized();
        web.get().uri("/admin/").header("Authorization", "Bearer junk").exchange().expectStatus().isUnauthorized();
    }

    @Test
    void validTokenIsLetThroughToTheRouter() {
        // no backend is registered in this test, so a non-401 (503/5xx) proves the JWT check passed
        String token = new JwtUtil("test-secret-test-secret-test-secret-12", 60_000).generate("a@b.com");
        web.get().uri("/api/v1/route/").header("Authorization", "Bearer " + token).exchange()
                .expectStatus().value(s -> assertTrue(s != 401, "got " + s));
    }

    @Test
    void loginAndRegisterArePublic() {
        web.post().uri("/user-service/login").exchange().expectStatus().value(s -> assertTrue(s != 401, "got " + s));
    }

    @Test
    void corsPreflightIsAnswered() {
        web.options().uri("http://localhost:" + port + "/api/v1/route/").header("Origin", "http://localhost:3000")
                .header("Access-Control-Request-Method", "GET").exchange()
                .expectStatus().isOk().expectHeader().valueEquals("Access-Control-Allow-Origin", "http://localhost:3000");
    }
}
