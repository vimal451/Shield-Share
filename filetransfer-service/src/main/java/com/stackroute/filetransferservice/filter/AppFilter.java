package com.stackroute.filetransferservice.filter;

import com.stackroute.common.security.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/** Requires a valid Bearer JWT on every API call and exposes its subject as the {@code createdBy} attribute. */
@Component
public class AppFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public AppFilter(@Value("${jwt.secret}") String secret,
                     @Value("${jwt.ttl-millis:86400000}") long ttl) {
        this.jwtUtil = new JwtUtil(secret, ttl);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String p = request.getRequestURI();
        return "OPTIONS".equals(request.getMethod()) || p.startsWith("/actuator");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String token = JwtUtil.bearer(request.getHeader("Authorization"));
        String user = token == null ? null : jwtUtil.subjectOrNull(token);
        if (user == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid Token");
            return; // do not continue the chain once the request has been rejected
        }
        request.setAttribute("createdBy", user);
        filterChain.doFilter(request, response);
    }
}
