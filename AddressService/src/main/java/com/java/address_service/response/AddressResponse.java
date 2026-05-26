package com.java.address_service.response;

import com.java.address_service.enums.Type;
import lombok.Data;
import org.springframework.javapoet.TypeVariableName;

@Data
public class AddressResponse {
    private Long id;
    private Long userId;
    private String fullName;
    private String mobileNumber;
    private String email;
    private String doorNumber;
    private String landmark;
    private String street;
    private String city;
    private String state;
    private String country;
    private String pincode;
    private boolean isDefault;
    private Type type;
}
