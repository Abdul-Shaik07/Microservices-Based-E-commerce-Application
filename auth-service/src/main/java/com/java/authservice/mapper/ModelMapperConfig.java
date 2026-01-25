package com.java.authservice.mapper;

import com.java.authservice.dto.UserRequest;
import com.java.authservice.model.UserEntity;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper getModelMapper() {
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.typeMap(UserRequest.class, UserEntity.class)
                .addMappings(mapper -> mapper.skip(UserEntity::setId));
        return modelMapper;
    }
}
