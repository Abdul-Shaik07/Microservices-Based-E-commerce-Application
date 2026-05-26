package com.java.address_service.mapper;

import com.java.address_service.dto.AddressDto;
import com.java.address_service.model.Address;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ui.Model;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper getModelMapper() {

        ModelMapper modelMapper = new ModelMapper();
        modelMapper.typeMap(AddressDto.class,Address.class)
                .addMappings(mapper -> {
                        mapper.skip(Address::setUserId);
                        mapper.skip(Address::setId);
                        });
        return modelMapper;
    }
}
