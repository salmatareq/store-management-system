package com.example.demo.dto.request;

import jakarta.validation.constraints.*;


public record QuantityRequest(
        @NotNull(message = "quantity is required")
        @Min(value = 1, message = "quantity must be at least 1")
        @Max(value = 1000, message = "quantity must be at most 1000")
        Integer quantity
) {
}
