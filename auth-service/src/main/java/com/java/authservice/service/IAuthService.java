package com.java.authservice.service;

import com.java.authservice.dto.UserRequest;
import com.java.authservice.model.UserEntity;
import com.java.authservice.response.UserResponse;

public interface IAuthService {

    UserResponse registerUser(UserRequest userRequest);
    UserResponse findByUsername(String username);

}
