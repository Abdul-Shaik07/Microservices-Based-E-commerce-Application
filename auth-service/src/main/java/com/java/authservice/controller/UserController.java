package com.java.authservice.controller;

import com.java.authservice.dto.UserRequest;
import com.java.authservice.response.UserResponse;
import com.java.authservice.service.IAuthService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth/api")

@RequiredArgsConstructor
public class UserController {

    private final IAuthService iAuthService;

    @PostMapping("/registerUser")
    public ResponseEntity<UserResponse> registerUser(@RequestBody UserRequest userRequest) {
//        System.out.println("controller check");
        return ResponseEntity.ok(iAuthService.registerUser(userRequest));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody UserRequest userRequest) {
//        System.out.println("Login ----");
        return ResponseEntity.ok(iAuthService.login(userRequest));
    }

    @PutMapping("/update-user")
    public ResponseEntity<UserResponse> updateUser(@RequestBody UserRequest userRequest,
                                                   HttpServletRequest httpServletRequest) {
        String username = httpServletRequest.getHeader("X-User-Name");
        return ResponseEntity.status(201).body(iAuthService.updateUser(userRequest, username));
    }

    @GetMapping("/get-user-profile")
    public ResponseEntity<UserResponse> getUserProfile(HttpServletRequest httpServletRequest) {
        String username = httpServletRequest.getHeader("X-User-Name");
        return ResponseEntity.status(200).body(iAuthService.getUserProfile(username));
    }

}
