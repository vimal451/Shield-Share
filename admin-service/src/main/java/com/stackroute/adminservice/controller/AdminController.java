package com.stackroute.adminservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @GetMapping("/")
    public ResponseEntity<?> dashboard() {
        return ResponseEntity.ok(Map.of("service", "admin-service", "status", "UP"));
    }

    // The three endpoints below are planned features. They answer 501 instead of an empty 200.
    @GetMapping("/history")
    public ResponseEntity<?> history() {
        return notImplemented();
    }

    @GetMapping("/user")
    public ResponseEntity<?> userListPage() {
        return notImplemented();
    }

    @PostMapping("/{username}/mail")
    public ResponseEntity<?> sendMail(@PathVariable String username) {
        return notImplemented();
    }

    private static ResponseEntity<?> notImplemented() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).body(Map.of("error", "Not implemented yet"));
    }
}
