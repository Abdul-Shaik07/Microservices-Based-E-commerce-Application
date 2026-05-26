package com.productservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ProductEvent {

    private Long productId;
    private String productName;
    private List<SizeStockEvent> sizeStock;
}
