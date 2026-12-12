package com.stackroute.userservice.controller;

import com.stackroute.common.security.JwtUtil;
import com.stackroute.userservice.exceptions.EmailIdAlreadyExistException;
import com.stackroute.userservice.exceptions.EmailIdNotExistException;
import com.stackroute.userservice.filter.JwtAuthFilter;
import com.stackroute.userservice.model.User;
import com.stackroute.userservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/user-service")
public class UserServiceController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    public UserServiceController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping("/")
    public ResponseEntity<String> home() {
        return ResponseEntity.ok("Welcome to Shield-Share");
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody User user) throws EmailIdAlreadyExistException {
        userService.saveUser(user);
        return new ResponseEntity<>("User Registered Successfully..", HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String email = body.get("emailId");
        String password = body.get("password");
        if (email == null || password == null || userService.validateUser(email, password) == null) {
            return new ResponseEntity<>("Invalid Username/ Password", HttpStatus.UNAUTHORIZED);
        }
        return ResponseEntity.ok(Map.of("emailId", email, "token", jwtUtil.generate(email)));
    }

    @GetMapping(value = "/users/{email}", produces = "application/json")
    public ResponseEntity<?> getUser(@PathVariable("email") String email,
                                     @RequestAttribute(JwtAuthFilter.SUBJECT_ATTR) String caller)
            throws EmailIdNotExistException {
        if (!email.equals(caller)) return forbidden();
        return ResponseEntity.ok(userService.getUserByEmail(email));
    }

    @PutMapping({"/users/{email}", "/usersbyemail/{email}"})
    public ResponseEntity<?> updateUser(@PathVariable("email") String email, @RequestBody User update,
                                        @RequestAttribute(JwtAuthFilter.SUBJECT_ATTR) String caller)
            throws EmailIdNotExistException {
        if (!email.equals(caller)) return forbidden();
        return ResponseEntity.ok(userService.updateUserByEmailId(email, update));
    }

    @PutMapping("/users/{email}/password")
    public ResponseEntity<?> changePassword(@PathVariable("email") String email, @RequestBody Map<String, String> body,
                                            @RequestAttribute(JwtAuthFilter.SUBJECT_ATTR) String caller)
            throws EmailIdNotExistException {
        if (!email.equals(caller)) return forbidden();
        String current = body.get("currentPassword");
        String next = body.get("newPassword");
        if (current == null || next == null || next.isBlank()) {
            return new ResponseEntity<>("currentPassword and newPassword are required", HttpStatus.BAD_REQUEST);
        }
        if (!userService.changePassword(email, current, next)) {
            return new ResponseEntity<>("Current password is incorrect", HttpStatus.FORBIDDEN);
        }
        return ResponseEntity.ok("Password changed");
    }

    @DeleteMapping("/users/{email}")
    public ResponseEntity<?> deleteUser(@PathVariable("email") String email,
                                        @RequestAttribute(JwtAuthFilter.SUBJECT_ATTR) String caller)
            throws EmailIdNotExistException {
        if (!email.equals(caller)) return forbidden();
        userService.deleteUserByEmailId(email);
        return ResponseEntity.ok("User deleted Successfully");
    }

    private static ResponseEntity<String> forbidden() {
        return new ResponseEntity<>("You can only access your own account", HttpStatus.FORBIDDEN);
    }
}
