package com.orderservice.client;

import com.orderservice.response.AddressResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "ADDRESS-SERVICE")
public interface AddressClient {

    @GetMapping("/address/api/getDefaultAddress")
    AddressResponse getDefaultAddress(@RequestHeader("X-User-Id") Long userId);

}
