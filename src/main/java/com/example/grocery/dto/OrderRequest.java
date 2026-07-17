package com.example.grocery.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Set;

public record OrderRequest(
        @NotNull Long customerId,
        @NotEmpty Set<@NotNull Long> groceryItemIds,
        LocalDateTime orderDate) {}
