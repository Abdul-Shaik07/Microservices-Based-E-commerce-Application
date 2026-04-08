package com.orderservice.mapper;

import com.orderservice.model.Order;
import com.orderservice.response.OrderResponse;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {

    private ModelMapper modelMapper;

    @Bean
    public ModelMapper getModelMapper() {
//        modelMapper.typeMap(Order.class, OrderResponse.class)
//                .addMappings(mapper -> {
//                    mapper.map(Order::getOrderId, OrderResponse::setOrderId);
//                    mapper.map(Order::getOrderItems, OrderResponse::setOrderItemResponse);
//                });
        return new ModelMapper();
    }
}
