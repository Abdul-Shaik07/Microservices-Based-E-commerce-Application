package com.java.authservice.service;

import com.java.authservice.dto.UserRequest;
import com.java.authservice.model.UserEntity;
import com.java.authservice.response.UserResponse;

import java.util.Map;

public interface IAuthService {

    UserResponse registerUser(UserRequest userRequest);
    Map<String, String> login(UserRequest userRequest);
    UserResponse updateUser(UserRequest userRequest, String username);

    UserResponse getUserProfile(String username);
}
