package com.java.address_service.controller;
import com.java.address_service.dto.AddressDto;
import com.java.address_service.response.AddressResponse;
import com.java.address_service.service.IAddressService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/address/api")
@RequiredArgsConstructor
public class AddressController {
    
    private final IAddressService iAddressService;
    
    @PostMapping("/registerAddress")
    public ResponseEntity<AddressResponse> registerAddress(@RequestBody @Valid AddressDto addressDto,
                                                           HttpServletRequest httpServletRequest) {
        Long userId = Long.parseLong(httpServletRequest.getHeader("X-User-Id"));
        return ResponseEntity.status(201).body(iAddressService.registerAddress(addressDto, userId));
    }

    @PutMapping("/updateAddress/{id}")
    public ResponseEntity<AddressResponse> updateAddress(@RequestBody @Valid AddressDto addressDto,
                                                         @PathVariable Long id,
                                                         HttpServletRequest httpServletRequest) {
        Long userId = Long.parseLong(httpServletRequest.getHeader("X-User-Id"));
        return ResponseEntity.status(201).body(iAddressService.updateAddress(addressDto, userId, id));
    }

    @GetMapping("/getAddresses")
    public ResponseEntity<List<AddressResponse>> findByUserId(HttpServletRequest httpServletRequest) {
        Long userId = Long.parseLong(httpServletRequest.getHeader("X-User-Id"));
        return ResponseEntity.status(200).body(iAddressService.findByUserId(userId));
    }

    @DeleteMapping("deleteAddressById/{id}")
    public ResponseEntity<String> deleteAddressById(@PathVariable Long id,
                                                    HttpServletRequest httpServletRequest) {
        Long userId = Long.parseLong(httpServletRequest.getHeader("X-User-Id"));
        iAddressService.deleteAddressById(id, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/getDefaultAddress")
    public ResponseEntity<AddressResponse> getDefaultAddress(HttpServletRequest httpServletRequest) {
        Long userId = Long.parseLong(httpServletRequest.getHeader("X-User-Id"));
        return ResponseEntity.status(200).body(iAddressService.getDefaultAddress(userId));
    }

    @PatchMapping("setDefaultAddress/{id}")
    public ResponseEntity<String> setDefaultAddress(@PathVariable Long id, HttpServletRequest httpServletRequest) {
        Long userId = Long.parseLong(httpServletRequest.getHeader("X-User-Id"));
        iAddressService.setDefaultAddress(userId, id);
        return ResponseEntity.ok("Default address updated successfully");
    }

    @GetMapping("/nonDefaultAddress")
    public ResponseEntity<List<AddressResponse>> getNonDefaultAddress(HttpServletRequest httpServletRequest) {
        Long userId = Long.parseLong(httpServletRequest.getHeader("X-User-Id"));
        return ResponseEntity.status(200).body(iAddressService.getNonDefaultAddress(userId));
    }
}
