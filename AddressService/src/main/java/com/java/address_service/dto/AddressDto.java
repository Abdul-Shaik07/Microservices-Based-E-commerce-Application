package com.java.address_service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.java.address_service.enums.Type;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddressDto {

    @NotBlank(message = "Full name is required")
    @Size(min = 3, max = 50, message = "Full name must be between 3 and 50 characters")
    private String fullName;

    @NotNull(message = "Mobile number is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Mobile number must be valid (10 digits, starts with 6-9)")
    private String mobileNumber; // ⚠️ change to String (important)

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "door number is required")
    @Size(min = 1, max = 20, message = "Door Number must be between 10 and 20 characters")
    private String doorNumber;

    @NotBlank(message = "landmark is required")
    private String landmark;

    @NotBlank(message = "street is required")
    private String street;

    @NotBlank(message = "city is required")
    private String city;

    @NotBlank(message = "State is required")
    @Size(min = 2, max = 50, message = "State must be valid")
    private String state;

    @NotBlank(message = "Country is required")
    private String country;

    @NotNull(message = "Pincode is required")
    @Pattern(regexp = "^[1-9][0-9]{5}$", message = "Pin code must be 6 digits")
    private String pincode;

//    @NotNull(message = "UserId is required")
    private Long userId;
    @JsonProperty("isDefault")
    private boolean isDefault;
    @NotNull(message = "type is required")
    private Type type;
}
