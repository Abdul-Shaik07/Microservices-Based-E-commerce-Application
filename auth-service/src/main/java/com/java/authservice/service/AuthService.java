package com.java.authservice.service;

import com.java.authservice.dto.UserRequest;
import com.java.authservice.model.Role;
import com.java.authservice.model.UserEntity;
import com.java.authservice.repository.UserRepository;
import com.java.authservice.response.UserResponse;
import com.java.authservice.securityservice.JwtService;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService implements IAuthService {

    private final UserRepository userRepository;

    private final BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();

    private final ModelMapper modelMapper;

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;


    @Override
    public UserResponse registerUser(UserRequest userRequest) {

//        System.out.println("first debug");

        UserEntity userEntity = modelMapper.map(userRequest, UserEntity.class);
        userEntity.setPassword(bCryptPasswordEncoder.encode(userEntity.getPassword()));
        userEntity.setRole(Role.USER);
//        System.out.println("checking ...");
        userRepository.save(userEntity);
        return mapToResponse(userEntity);
    }

    @Override
    public Map<String, String> login(UserRequest userRequest) {

        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken
                = new UsernamePasswordAuthenticationToken(userRequest.getUsername(), userRequest.getPassword());
        Authentication authentication = authenticationManager.authenticate(usernamePasswordAuthenticationToken);
//        if(!authenticated) {
//            throw new RuntimeException("Invalid Credentials!, Please Login with your correct credentials");
//        }
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        assert userDetails != null;
        String role = userDetails.getAuthorities()
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Role not found"))
                .getAuthority();

        UserEntity byUsername = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(()-> new RuntimeException("user not found"));

        String token = jwtService.generateToken(byUsername);
        log.info("Token generated: {}", token);
//        System.out.println("TOKEN-AUTH-SERVICE: " +token);
        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        response.put("role", role);
        return response;
    }

    @Override
    public UserResponse updateUser(UserRequest userRequest, String username) {

        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("user not found"));

//        String username = Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName();
//
//        UserEntity user = userRepository.findByUsername(username)
//                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setUsername(userRequest.getUsername());
        user.setEmail(userRequest.getEmail());
        user.setMobileNumber(userRequest.getMobileNumber());
        UserEntity updatedUser = userRepository.save(user);
        return mapToResponse(updatedUser);
    }

    @Override
    public UserResponse getUserProfile(String username) {
//        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("user not found"));

        return mapToResponse(user);
    }

    private UserResponse mapToResponse(UserEntity userEntity) {
//        UserResponse userResponse = new UserResponse();
//        userResponse.setUsername(userEntity.getUsername());
//        userResponse.setPassword(userEntity.getPassword());
//        userResponse.setEmail(userEntity.getEmail());
//        userResponse.setMobileNumber(userEntity.getMobileNumber());
//        userResponse.setRole(userEntity.getRole());
        return modelMapper.map(userEntity, UserResponse.class);

    }
}
