package com.java.authservice.controller;

import com.java.authservice.dto.UserRequest;
import com.java.authservice.response.UserResponse;
import com.java.authservice.service.IAuthService;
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
}
