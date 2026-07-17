package com.example.grocery.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(Long id, CustomerSummary customer, List<ItemSummary> items,
                            LocalDateTime orderDate, BigDecimal totalPrice) {
    public record CustomerSummary(Long id, String name, String email) {}
    public record ItemSummary(Long id, String name, String category, BigDecimal price) {}
}
