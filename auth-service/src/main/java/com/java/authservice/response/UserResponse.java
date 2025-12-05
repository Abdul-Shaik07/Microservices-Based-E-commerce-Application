package com.java.authservice.response;

import com.java.authservice.model.Role;
import lombok.Data;

@Data
public class UserResponse {
    private Long id;
    private String username;
    private String password;
    private String email;
    private String mobileNumber;
    private Role role;
}
