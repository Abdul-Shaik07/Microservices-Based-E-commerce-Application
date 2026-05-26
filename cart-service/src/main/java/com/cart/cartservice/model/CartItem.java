package com.cart.cartservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
public class CartItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long productId;
    private String productName;
    private String description;
    private Double price;
    private Integer quantity;
    private String size;
    @ManyToOne
    @JoinColumn(name = "cart_id")
    private Cart cart;
}
