package com.orderservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeliveryAddressEvent {
    private String fullName;
    private String mobileNumber;
    private String doorNumber;
    private String landmark;
    private String street;
    private String city;
    private String state;
    private String country;
    private String pincode;
}
