package com.stackroute.authenticationservice.controller;

import com.stackroute.common.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** Token introspection: lets any client or service ask "is this token valid, and whose is it?". */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtUtil jwtUtil;

    public AuthController(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @GetMapping("/validate")
    public ResponseEntity<?> validate(@RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = JwtUtil.bearer(authorization);
        String subject = token == null ? null : jwtUtil.subjectOrNull(token);
        if (subject == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("valid", false));
        }
        return ResponseEntity.ok(Map.of("valid", true, "subject", subject));
    }
}
