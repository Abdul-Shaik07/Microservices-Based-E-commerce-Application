package com.java.address_service.service;
import com.java.address_service.dto.AddressDto;
import com.java.address_service.exception.AddressNotFoundException;
import com.java.address_service.exception.UserNotFoundException;
import com.java.address_service.model.Address;
import com.java.address_service.repository.AddressRepository;
import com.java.address_service.response.AddressResponse;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AddressService implements IAddressService {

    private final AddressRepository addressRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public AddressResponse registerAddress(AddressDto addressDto, Long userId) {
        if(userId == null) {
            throw new UserNotFoundException("user not found to add address");
        }
        boolean count = addressRepository.countByUserId(userId) == 0;
        if(addressDto.isDefault()) {
            addressRepository.clearDefaultForUser(userId);
        }
        boolean isDefault = count || addressDto.isDefault();
        Address address = modelMapper.map(addressDto, Address.class);
        address.setUserId(userId);
        address.setDefault(isDefault);
        Address savedAddress = addressRepository.save(address);
        return mapToResponse(savedAddress);
    }

    @Override
    @Transactional
    public AddressResponse updateAddress(AddressDto addressDto, Long userId, Long id) {
        if(userId == null) {
            throw new UserNotFoundException("user not found to add address");
        }
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new AddressNotFoundException("Address not found"));
        if(!address.getUserId().equals(userId)) {
            throw new UserNotFoundException("user not found");
        }
        modelMapper.map(addressDto, address);
        // 🥉 If user wants to make this address default
        if (addressDto.isDefault()) {
            addressRepository.clearDefaultForUser(userId);
            address.setDefault(true);
        }
        // 🧠 Prevent removing default accidentally
        if (!addressDto.isDefault() && address.isDefault()) {
            throw new RuntimeException("Cannot remove default address directly. Set another address as default.");
        }
        address.setUserId(userId);
        Address updatedAddress = addressRepository.save(address);
        return mapToResponse(updatedAddress);
    }

    @Override
    public List<AddressResponse> findByUserId(Long userId) {
        List<Address> addresses = addressRepository.getByUserId(userId);
        if(addresses.isEmpty()) {
            throw new UserNotFoundException("user not found");
        }
        return addresses.stream()
                .map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public void deleteAddressById(Long id, Long userId) {

        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new AddressNotFoundException("id not found to delete"));
        if(!address.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized to delete this address");
        }
        boolean isDefault = address.isDefault();
        addressRepository.deleteById(id);
        addressRepository.flush();
        if(isDefault) {
            List<Address> addressList = addressRepository.getByUserId(userId);
            if(!addressList.isEmpty()) {
                Address firstAddress = addressList.get(0);
                firstAddress.setDefault(true);
                addressRepository.save(firstAddress);
            }
        }
    }

    @Override
    public AddressResponse getDefaultAddress(Long userId) {
        Address defaultAddress = addressRepository.findByUserIdAndIsDefaultTrue(userId);

//        if(defaultAddress.isDefault()) {
//            throw new DefaultAddressNotFoundException("no default address found");
//        }
               // .orElseThrow(() -> DefaultAddressNotFoundException("no default address found"));

        return mapToResponse(defaultAddress);
    }

    @Override
    @Transactional
    public void setDefaultAddress(Long userId, Long id) {
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new AddressNotFoundException("address not found"));
        if(!address.getUserId().equals(userId)) {
            throw new UserNotFoundException("user not found to set default");
        }

        addressRepository.clearDefaultForUser(userId);
        address.setDefault(true);
        addressRepository.save(address);
    }

    @Override
    public List<AddressResponse> getNonDefaultAddress(Long userId) {
        List<Address> byUserIdAndIsDefaultFalse = addressRepository.findByUserIdAndIsDefaultFalse(userId);
        return byUserIdAndIsDefaultFalse.stream()
                .map(this::mapToResponse).toList();
    }

    private AddressResponse mapToResponse(Address address) {
        return modelMapper.map(address, AddressResponse.class);
    }
}
