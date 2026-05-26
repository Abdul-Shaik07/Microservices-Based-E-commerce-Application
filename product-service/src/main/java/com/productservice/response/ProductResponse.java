package com.productservice.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;


@Data
public class ProductResponse {
    private Long id;
    private String productName;
    private String description;
    private String category;
    private Double price;
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    private LocalDateTime createdAt;
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    private LocalDateTime updatedAt;
    private boolean isDeleted;
    private List<InventoryResponse> sizeStock;
}
