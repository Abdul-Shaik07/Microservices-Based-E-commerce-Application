package com.java.authservice.service;

import com.java.authservice.dto.UserRequest;
import com.java.authservice.repository.UserRepository;
import com.java.authservice.response.UserResponse;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService implements IAuthService {

    private final UserRepository userRepository;

    @Override
    public UserResponse registerUser(UserRequest userRequest) {
        return null;
    }

    @Override
    public UserResponse findByUsername(String username) {
        return null;
    }
}
