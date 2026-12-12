package com.stackroute.userservice.filter;

import com.stackroute.common.security.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/** Everything except login/register/health requires a valid Bearer token. */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    public static final String SUBJECT_ATTR = "authenticatedEmail";
    private final JwtUtil jwtUtil;

    public JwtAuthFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String p = request.getRequestURI();
        return "OPTIONS".equals(request.getMethod())
                || p.equals("/user-service/login") || p.equals("/user-service/register")
                || p.equals("/user-service/") || p.equals("/user-service")
                || p.startsWith("/actuator");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String token = JwtUtil.bearer(req.getHeader("Authorization"));
        String subject = token == null ? null : jwtUtil.subjectOrNull(token);
        if (subject == null) {
            res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid Token");
            return;
        }
        req.setAttribute(SUBJECT_ATTR, subject);
        chain.doFilter(req, res);
    }
}
