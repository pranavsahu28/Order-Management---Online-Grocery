package com.example.grocery.repository;

import com.example.grocery.model.GroceryOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroceryOrderRepository extends JpaRepository<GroceryOrder, Long> {
    boolean existsByCustomerId(Long customerId);
    boolean existsByItemsId(Long itemId);
}
