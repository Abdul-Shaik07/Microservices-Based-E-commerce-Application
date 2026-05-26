package com.java.address_service.service;
import com.java.address_service.dto.AddressDto;
import com.java.address_service.response.AddressResponse;
import java.util.List;

public interface IAddressService {
    AddressResponse registerAddress(AddressDto addressDto, Long userId);
    AddressResponse updateAddress(AddressDto addressDto, Long userId, Long id);
    List<AddressResponse> findByUserId(Long userId);
    void deleteAddressById(Long id, Long userId);
    AddressResponse getDefaultAddress(Long userId);
    void setDefaultAddress(Long userId, Long id);
    List<AddressResponse> getNonDefaultAddress(Long userId);
}
