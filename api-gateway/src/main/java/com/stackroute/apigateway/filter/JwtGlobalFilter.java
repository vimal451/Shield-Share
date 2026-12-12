package com.stackroute.apigateway.filter;

import com.stackroute.common.security.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Set;

/** Rejects every request without a valid JWT, except login/register and CORS pre-flight. */
@Component
public class JwtGlobalFilter implements GlobalFilter, Ordered {

    static final Set<String> PUBLIC_PATHS = Set.of("/user-service/login", "/user-service/register", "/user-service/");

    private final JwtUtil jwtUtil;

    public JwtGlobalFilter(@Value("${jwt.secret}") String secret,
                           @Value("${jwt.ttl-millis:86400000}") long ttl) {
        this.jwtUtil = new JwtUtil(secret, ttl);
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        if (HttpMethod.OPTIONS.equals(exchange.getRequest().getMethod())
                || PUBLIC_PATHS.contains(path) || path.startsWith("/actuator")) {
            return chain.filter(exchange);
        }
        String token = JwtUtil.bearer(exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
        if (token == null || jwtUtil.subjectOrNull(token) == null) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
