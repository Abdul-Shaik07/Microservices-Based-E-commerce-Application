package com.java.address_service.model;

import com.java.address_service.enums.Type;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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
    @Enumerated(EnumType.STRING )
    private Type type;
}
