package com.orderservice.repository;

import com.orderservice.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> getOrdersByUserId(Long userId);
    Page<Order> getOrdersByPaginationWithUserId(Long userId, Pageable pageable);
}
